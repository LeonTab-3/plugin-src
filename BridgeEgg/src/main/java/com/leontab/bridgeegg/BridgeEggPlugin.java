package com.leontab.bridgeegg;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BridgeEggPlugin extends JavaPlugin implements Listener {

    private static final Material BRIDGE = Material.WHITE_WOOL;
    private static final int EGGS_PER_CRAFT = 4;
    private static final int BELOW = 2; // An egg starts at the eyes, and the bridge should be under the feet
    private static final double START = 2; // Not directly under the player, who may stand on something
    private static final BlockFace[] SHAPE = {BlockFace.SELF, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH,
            BlockFace.WEST};

    private final Map<Egg, Flight> flights = new HashMap<>();
    private final Set<Block> bridges = new HashSet<>();
    private NamespacedKey key;
    private int lastTicks;
    private double length;

    /** Where an egg started and where the bridge ends at the moment. */
    private static class Flight {
        final Player player;
        final Location start;
        Location last;

        Flight(Player player, Location start) {
            this.player = player;
            this.start = start;
            this.last = start;
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "egg");
        lastTicks = Math.max(1, Math.min(600, getConfig().getInt("seconds", 10))) * 20;
        length = Math.max(3, Math.min(100, getConfig().getInt("length", 30)));
        ShapedRecipe recipe = new ShapedRecipe(key, createItem(EGGS_PER_CRAFT));
        recipe.shape("WWW", "WEW", "WWW");
        recipe.setIngredient('W', Material.WHITE_WOOL);
        recipe.setIngredient('E', Material.EGG);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::followEggs, 1, 1);
    }

    @Override
    public void onDisable() {
        getServer().removeRecipe(key); // Otherwise a /reload would try to add it a second time
        List.copyOf(bridges).forEach(this::remove);
        flights.clear();
    }

    ItemStack createItem(int amount) {
        ItemStack item = new ItemStack(Material.EGG, amount);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Bridge Egg");
        meta.setLore(List.of(ChatColor.GRAY + "Throw it to build a bridge"));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    boolean isBridgeEgg(ItemStack item) {
        return item != null && item.getType() == Material.EGG && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Bridge Egg: " + ChatColor.YELLOW
                + "craft four of them from an egg with white wool around it.");
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Egg egg && egg.getShooter() instanceof Player player
                && isBridgeEgg(egg.getItem())) {
            flights.put(egg, new Flight(player, egg.getLocation()));
        }
    }

    @EventHandler
    public void onHatch(PlayerEggThrowEvent event) {
        if (isBridgeEgg(event.getEgg().getItem())) {
            event.setHatching(false);
        }
    }

    private void followEggs() {
        flights.entrySet().removeIf(entry -> !follow(entry.getKey(), entry.getValue()));
    }

    /** Returns false when the bridge is finished. */
    private boolean follow(Egg egg, Flight flight) {
        Location now = egg.getLocation();
        if (!flight.player.isOnline() || !now.getWorld().equals(flight.last.getWorld())) {
            return false;
        }
        // An egg flies further than one block in a tick
        Vector way = now.toVector().subtract(flight.last.toVector());
        int steps = (int) Math.ceil(way.length() * 2);
        for (int step = 1; step <= steps; step++) {
            Location point = flight.last.clone().add(way.clone().multiply((double) step / steps));
            double distance = point.distance(flight.start);
            if (distance > length) {
                return false;
            }
            if (distance >= START) {
                build(point.subtract(0, BELOW, 0).getBlock(), flight.player);
            }
        }
        flight.last = now;
        return egg.isValid();
    }

    void build(Block center, Player player) {
        for (BlockFace face : SHAPE) {
            Block block = center.getRelative(face);
            if (block.getY() < block.getWorld().getMinHeight() || block.getY() >= block.getWorld().getMaxHeight()
                    || !block.getType().isAir()
                    || !block.getWorld().getNearbyEntities(BoundingBox.of(block)).isEmpty()) {
                continue;
            }
            BlockState before = block.getState();
            block.setType(BRIDGE, false);
            // Other plugins may protect this place
            BlockPlaceEvent event = new BlockPlaceEvent(block, before, block.getRelative(BlockFace.DOWN),
                    createItem(1), player, true, EquipmentSlot.HAND);
            getServer().getPluginManager().callEvent(event);
            if (event.isCancelled() || !event.canBuild()) {
                before.update(true, false);
            } else {
                bridges.add(block);
                getServer().getScheduler().runTaskLater(this, () -> remove(block), lastTicks);
            }
        }
    }

    private void remove(Block block) {
        if (bridges.remove(block) && block.getType() == BRIDGE) {
            block.setType(Material.AIR);
        }
    }

    // The wool is only borrowed, so nobody may get it
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (bridges.remove(event.getBlock())) {
            event.setDropItems(false);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBurn(BlockBurnEvent event) {
        if (bridges.contains(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPush(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(bridges::contains)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPull(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(bridges::contains)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(bridges::contains);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(bridges::contains);
    }
}
