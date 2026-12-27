package com.leontab.supplydrop;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SupplyDropPlugin extends JavaPlugin implements Listener {

    private static final int MAX_ATTEMPTS = 10; // Every attempt may generate a chunk, so keep this low

    private final List<Loot> loot = new ArrayList<>();
    private final Random random = new Random();
    private int minPlayers;
    private int despawnMinutes;
    private int radius;

    // The chest nobody has opened yet, or null
    private Block chest;
    private int chestAgeMinutes;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minPlayers = getConfig().getInt("min-players", 2);
        despawnMinutes = Math.max(1, getConfig().getInt("despawn-minutes", 15));
        radius = Math.max(1, getConfig().getInt("radius", 1000));
        for (String line : getConfig().getStringList("loot")) {
            try {
                loot.add(Loot.parse(line));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Loot \"" + line + "\" in the config.yml is wrong: " + e.getMessage());
            }
        }

        getServer().getPluginManager().registerEvents(this, this);
        long interval = Math.max(1, getConfig().getLong("interval-minutes", 30)) * 60 * 20;
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (Bukkit.getOnlinePlayers().size() >= minPlayers) {
                startDrop();
            }
        }, interval, interval);
        getServer().getScheduler().runTaskTimer(this, this::ageChest, 60 * 20, 60 * 20);
    }

    @Override
    public void onDisable() {
        removeChest();
    }

    /** Returns false when no good place was found. */
    boolean startDrop() {
        World world = Bukkit.getWorld(getConfig().getString("world", "world"));
        if (world == null) {
            getLogger().warning("The world in the config.yml does not exist.");
            return false;
        }
        Block place = findPlace(world);
        if (place == null) {
            return false;
        }

        removeChest(); // At most one unopened chest at a time
        place.setType(Material.CHEST);
        fill(((Chest) place.getState()).getBlockInventory());
        chest = place;
        chestAgeMinutes = 0;

        Bukkit.broadcastMessage(ChatColor.GOLD + "A supply drop landed at " + ChatColor.YELLOW + "X " + place.getX()
                + ", Y " + place.getY() + ", Z " + place.getZ() + ChatColor.GOLD + "! It disappears in "
                + despawnMinutes + " minutes.");
        return true;
    }

    private Block findPlace(World world) {
        Location spawn = world.getSpawnLocation();
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            int x = spawn.getBlockX() + random.nextInt(radius * 2 + 1) - radius;
            int z = spawn.getBlockZ() + random.nextInt(radius * 2 + 1) - radius;
            // Check the border first, so no chunk is generated for nothing
            if (!world.getWorldBorder().isInside(new Location(world, x + 0.5, 0, z + 0.5))) {
                continue;
            }
            Block ground = world.getHighestBlockAt(x, z);
            // Not solid: water, lava, air. A chest on a chest would turn into somebody's double chest.
            if (ground.getType().isSolid() && ground.getType() != Material.CHEST
                    && ground.getY() + 1 < world.getMaxHeight() && !touchesChest(ground.getRelative(0, 1, 0))) {
                return ground.getRelative(0, 1, 0);
            }
        }
        return null;
    }

    private boolean touchesChest(Block block) {
        return block.getRelative(1, 0, 0).getType() == Material.CHEST
                || block.getRelative(-1, 0, 0).getType() == Material.CHEST
                || block.getRelative(0, 0, 1).getType() == Material.CHEST
                || block.getRelative(0, 0, -1).getType() == Material.CHEST;
    }

    private void fill(Inventory inventory) {
        List<ItemStack> items = new ArrayList<>();
        for (Loot entry : loot) {
            ItemStack item = entry.roll(random);
            if (item != null) {
                items.add(item);
            }
        }
        // Never an empty chest
        if (items.isEmpty() && !loot.isEmpty()) {
            Loot entry = loot.get(random.nextInt(loot.size()));
            items.add(new ItemStack(entry.material(), entry.min()));
        }

        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < inventory.getSize(); i++) {
            slots.add(i);
        }
        Collections.shuffle(slots, random);
        for (int i = 0; i < Math.min(items.size(), slots.size()); i++) {
            inventory.setItem(slots.get(i), items.get(i));
        }
    }

    private void ageChest() {
        if (chest != null && ++chestAgeMinutes >= despawnMinutes) {
            removeChest();
            Bukkit.broadcastMessage(ChatColor.GRAY + "Nobody found the supply drop. It is gone.");
        }
    }

    private void removeChest() {
        if (chest == null) {
            return;
        }
        if (chest.getState() instanceof Chest state) {
            state.getBlockInventory().clear();
            chest.setType(Material.AIR);
        }
        chest = null;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        Location location = event.getInventory().getLocation();
        if (chest != null && location != null && location.getBlock().equals(chest)) {
            found(event.getPlayer().getName());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (event.getBlock().equals(chest)) {
            found(event.getPlayer().getName());
        }
    }

    // From now on it is a normal chest that belongs to the players
    private void found(String playerName) {
        chest = null;
        Bukkit.broadcastMessage(ChatColor.YELLOW + playerName + ChatColor.GOLD + " found the supply drop!");
    }

    Block getChest() {
        return chest;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!startDrop()) {
            sender.sendMessage(ChatColor.RED + "No good place found. Please try again.");
        }
        return true;
    }
}
