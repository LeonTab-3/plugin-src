package com.leontab.elevator;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ElevatorPlugin extends JavaPlugin implements Listener {

    // A jump starts with 0.42 blocks in the first tick
    private static final double JUMP = 0.4;
    private static final long PAUSE_MILLIS = 400;

    private final Map<UUID, Long> lastRide = new HashMap<>();
    private Material blockType;
    private int maxDistance;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        String name = getConfig().getString("block", "LAPIS_BLOCK");
        blockType = Material.matchMaterial(name);
        if (blockType == null || !blockType.isSolid()) {
            getLogger().warning("Unknown block " + name + " in the config.yml, using LAPIS_BLOCK.");
            blockType = Material.LAPIS_BLOCK;
        }
        maxDistance = Math.max(3, getConfig().getInt("max-distance", 30));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null || event.getTo().getY() - event.getFrom().getY() < JUMP) {
            return;
        }
        Block floor = blockBelow(event.getFrom());
        // Not when the player steps up onto a neighbouring block
        if (floor.getType() == blockType && floor.getX() == event.getTo().getBlockX()
                && floor.getZ() == event.getTo().getBlockZ()) {
            ride(event.getPlayer(), floor, 1);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent event) {
        Block floor = blockBelow(event.getPlayer().getLocation());
        if (event.isSneaking() && floor.getType() == blockType) {
            ride(event.getPlayer(), floor, -1);
        }
    }

    // A tiny bit below the feet, so that it only counts when the player stands right on the block
    private static Block blockBelow(Location feet) {
        return feet.clone().subtract(0, 0.1, 0).getBlock();
    }

    private void ride(Player player, Block from, int direction) {
        long now = System.currentTimeMillis();
        if (now - lastRide.getOrDefault(player.getUniqueId(), 0L) < PAUSE_MILLIS) {
            return;
        }
        Block target = findFloor(from, direction);
        if (target == null) {
            return;
        }
        lastRide.put(player.getUniqueId(), now);

        Location destination = player.getLocation();
        destination.setY(target.getY() + 1);
        // One tick later, because a teleport inside of a move event confuses the server
        getServer().getScheduler().runTask(this, () -> {
            if (player.teleport(destination)) {
                player.setFallDistance(0);
                player.playSound(destination, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.5f);
            }
        });
    }

    /** Finds the next floor with enough room for a player, or null. */
    Block findFloor(Block from, int direction) {
        for (int i = 1; i <= maxDistance; i++) {
            int y = from.getY() + i * direction;
            if (y < from.getWorld().getMinHeight() || y >= from.getWorld().getMaxHeight()) {
                return null;
            }
            Block block = from.getWorld().getBlockAt(from.getX(), y, from.getZ());
            if (block.getType() == blockType && !block.getRelative(0, 1, 0).getType().isSolid()
                    && !block.getRelative(0, 2, 0).getType().isSolid()) {
                return block;
            }
        }
        return null;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastRide.remove(event.getPlayer().getUniqueId());
    }
}
