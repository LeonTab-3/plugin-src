package com.leontab.pathmaker;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class PathMakerPlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> NEXT = Map.of(Material.GRASS_BLOCK, Material.COARSE_DIRT,
            Material.COARSE_DIRT, Material.DIRT_PATH);

    private record Trace(int steps, long time) {
    }

    private final Map<Block, Trace> traces = new HashMap<>();
    private int maxSteps;
    private long forgetMillis;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxSteps = Math.max(2, getConfig().getInt("steps", 30));
        forgetMillis = Math.max(1, getConfig().getLong("forget-minutes", 60)) * 60_000;
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            long now = System.currentTimeMillis();
            traces.values().removeIf(trace -> now - trace.time() > forgetMillis);
        }, 1200, 1200);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null || event.getPlayer().isFlying() || event.getPlayer().isGliding()
                || event.getPlayer().isInsideVehicle() || event.getPlayer().getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        Block ground = event.getTo().getBlock().getRelative(BlockFace.DOWN);
        if (ground.equals(event.getFrom().getBlock().getRelative(BlockFace.DOWN))
                || !NEXT.containsKey(ground.getType())) {
            return;
        }
        int steps = traces.getOrDefault(ground, new Trace(0, 0)).steps() + 1;
        if (steps < maxSteps) {
            traces.put(ground, new Trace(steps, System.currentTimeMillis()));
            return;
        }
        traces.remove(ground);
        // Plugins that protect land see it like a change by an entity
        EntityChangeBlockEvent change = new EntityChangeBlockEvent(event.getPlayer(), ground,
                NEXT.get(ground.getType()).createBlockData());
        getServer().getPluginManager().callEvent(change);
        if (!change.isCancelled()) {
            ground.setType(NEXT.get(ground.getType()));
        }
    }
}
