package com.leontab.conveyorbelt;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class ConveyorBeltPlugin extends JavaPlugin implements Listener {

    private static final List<BlockFace> WAYS = List.of(BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH,
            BlockFace.EAST);

    private record Place(UUID world, int x, int y, int z) {

        static Place of(Block block) {
            return new Place(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
        }

        String name() {
            return world + "," + x + "," + y + "," + z;
        }
    }

    private SpecialItem belt;
    private DataFile data;
    private final Map<Place, BlockFace> belts = new HashMap<>();
    private double speed;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        speed = Math.max(0.02, Math.min(1, getConfig().getDouble("speed", 0.15)));
        belt = new SpecialItem(this, "conveyorbelt", Material.BLACK_GLAZED_TERRACOTTA, "Conveyor belt",
                "Carries everything forward").craftedFrom(8, "KKK", "IRI", "KKK", Map.of('K', Material.DRIED_KELP, 'I',
                Material.IRON_INGOT, 'R', Material.REDSTONE));
        data = new DataFile(this, "belts.yml");
        for (String name : data.yaml.getKeys(false)) {
            String[] parts = name.split(",");
            belts.put(new Place(UUID.fromString(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3])), BlockFace.valueOf(data.yaml.getString(name)));
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::move, 2, 2);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return belt.give(sender, args);
    }

    static BlockFace faceOf(float yaw) {
        return WAYS.get(Math.floorMod(Math.round(yaw / 90), 4));
    }

    BlockFace wayOf(Block block) {
        return belts.get(Place.of(block));
    }

    private void set(Block block, BlockFace way) {
        Place place = Place.of(block);
        if (way == null) {
            belts.remove(place);
        } else {
            belts.put(place, way);
        }
        data.yaml.set(place.name(), way == null ? null : way.name());
        data.save();
    }

    private void move() {
        if (belts.isEmpty()) {
            return;
        }
        for (World world : getServer().getWorlds()) {
            for (Entity entity : world.getEntities()) {
                boolean stands = entity instanceof Player player && (player.isSneaking() || player.isFlying()
                        || player.getGameMode() == GameMode.SPECTATOR);
                if (!stands && entity.isOnGround() && (entity instanceof LivingEntity || entity instanceof Item)) {
                    Block below = entity.getLocation().subtract(0, 0.2, 0).getBlock();
                    BlockFace way = wayOf(below);
                    if (way != null) {
                        entity.setVelocity(push(entity.getLocation(), way, entity.getVelocity().getY()));
                    }
                }
            }
        }
    }

    /** Forward, and a little to the middle so that nothing falls off at the side. */
    Vector push(Location place, BlockFace way, double up) {
        double toMiddleX = (place.getBlockX() + 0.5 - place.getX()) * 0.2;
        double toMiddleZ = (place.getBlockZ() + 0.5 - place.getZ()) * 0.2;
        return way.getModX() != 0 ? new Vector(way.getModX() * speed, up, toMiddleZ)
                : new Vector(toMiddleX, up, way.getModZ() * speed);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (belt.is(event.getItemInHand())) {
            set(event.getBlock(), faceOf(event.getPlayer().getLocation().getYaw()));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || event.getItem() != null || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        BlockFace way = wayOf(event.getClickedBlock());
        if (way != null) {
            BlockFace next = WAYS.get((WAYS.indexOf(way) + 1) % 4);
            set(event.getClickedBlock(), next);
            event.getPlayer().sendMessage(ChatColor.YELLOW + "The belt moves to the "
                    + next.name().toLowerCase(Locale.ROOT) + " now.");
        }
    }

    private void drop(Block block) {
        set(block, null);
        block.getWorld().dropItemNaturally(block.getLocation(), belt.create(1));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (wayOf(event.getBlock()) == null) {
            return;
        }
        event.setDropItems(false);
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) {
            set(event.getBlock(), null);
        } else {
            drop(event.getBlock());
        }
    }

    private void explode(List<Block> blocks) {
        for (Block block : List.copyOf(blocks)) {
            if (wayOf(block) != null) {
                blocks.remove(block);
                block.setType(Material.AIR);
                drop(block);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        explode(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        explode(event.blockList());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPush(BlockPistonExtendEvent event) {
        event.setCancelled(event.getBlocks().stream().anyMatch(block -> wayOf(block) != null));
    }
}
