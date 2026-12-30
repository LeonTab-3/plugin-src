package com.leontab.spongedry;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SpongeDryPlugin extends JavaPlugin implements Listener {

    private static final Set<Material> FIRES = Set.of(Material.CAMPFIRE, Material.SOUL_CAMPFIRE, Material.FIRE,
            Material.LAVA, Material.MAGMA_BLOCK);

    private final Map<Block, Integer> drying = new HashMap<>(); // Seconds so far
    private int sunSeconds;
    private int fireSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sunSeconds = Math.max(1, getConfig().getInt("sun-seconds", 60));
        fireSeconds = Math.max(1, getConfig().getInt("campfire-seconds", 10));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::dry, 20, 20);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() == Material.WET_SPONGE) {
            drying.put(event.getBlock(), 0);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSoak(SpongeAbsorbEvent event) {
        drying.put(event.getBlock(), 0);
    }

    private void dry() {
        for (Block block : List.copyOf(drying.keySet())) {
            if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
                continue;
            }
            // A sponge that just took the water only becomes wet after the event
            if (block.getType() != Material.WET_SPONGE) {
                drying.remove(block);
                continue;
            }
            int needed = secondsFor(block);
            int seconds = drying.get(block) + (needed > 0 ? 1 : 0);
            if (needed > 0 && seconds >= needed) {
                block.setType(Material.SPONGE);
                drying.remove(block);
                block.getWorld().playSound(block.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 0.5f, 1.5f);
            } else {
                drying.put(block, seconds);
            }
        }
    }

    /** Returns 0 if the sponge does not dry here. */
    int secondsFor(Block block) {
        if (FIRES.contains(block.getRelative(BlockFace.DOWN).getType())) {
            return fireSeconds;
        }
        World world = block.getWorld();
        boolean sunny = world.getTime() < 12_000 && !world.hasStorm()
                && world.getHighestBlockYAt(block.getX(), block.getZ()) <= block.getY();
        return sunny ? sunSeconds : 0;
    }
}
