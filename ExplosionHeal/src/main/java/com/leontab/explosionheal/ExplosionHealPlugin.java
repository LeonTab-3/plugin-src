package com.leontab.explosionheal;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/** Only blocks without items inside are repaired. They drop nothing in return. */
public class ExplosionHealPlugin extends JavaPlugin implements Listener {

    private final Deque<BlockState> broken = new ArrayDeque<>();
    private long waitTicks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        waitTicks = Math.max(1, getConfig().getLong("seconds", 20)) * 20;
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Nothing must stay broken because the server stops
        while (!broken.isEmpty()) {
            restore(broken.removeFirst());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        boolean isTnt = event.getEntity() instanceof TNTPrimed || event.getEntity() instanceof ExplosiveMinecart;
        if (isTnt && !getConfig().getBoolean("tnt", false)) {
            return;
        }
        remember(event.blockList());
    }

    void remember(List<Block> blocks) {
        List<BlockState> states = new ArrayList<>();
        for (Block block : List.copyOf(blocks)) {
            BlockState state = block.getState();
            if (state instanceof TileState || block.getType() == Material.TNT || block.getType().isAir()) {
                continue;
            }
            blocks.remove(block);
            states.add(state);
        }
        // The lowest first, so that sand and plants have something below them
        states.sort(Comparator.comparingInt(BlockState::getY).thenComparing(state -> !state.getType().isSolid()));
        broken.addAll(states);
        for (int i = states.size() - 1; i >= 0; i--) {
            states.get(i).getBlock().setType(Material.AIR, false);
        }
        for (int i = 0; i < states.size(); i++) {
            BlockState state = states.get(i);
            getServer().getScheduler().runTaskLater(this, () -> {
                if (broken.remove(state)) {
                    restore(state);
                }
            }, waitTicks + i * 2L);
        }
    }

    private static void restore(BlockState state) {
        Material now = state.getBlock().getType();
        // Somebody may have built something new there
        if (now.isAir() || now == Material.WATER || now == Material.LAVA || now == Material.FIRE) {
            state.update(true, false);
        }
    }
}
