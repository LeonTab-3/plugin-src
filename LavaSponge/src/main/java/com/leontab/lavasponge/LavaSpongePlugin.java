package com.leontab.lavasponge;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class LavaSpongePlugin extends JavaPlugin implements Listener {

    private static final BlockFace[] SIDES = {BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST,
            BlockFace.SOUTH, BlockFace.WEST};
    private static final int STEPS = 6; // As far as sponges reach in water
    private static final int MOST_BLOCKS = 65;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlockPlaced();
        if (block.getType() == Material.SPONGE) {
            // Water comes first, and the server only soaks it up after the event
            getServer().getScheduler().runTask(this, () -> soakUp(block));
        }
    }

    private void soakUp(Block sponge) {
        if (sponge.getType() != Material.SPONGE) {
            return;
        }
        List<BlockState> dry = new ArrayList<>();
        for (Block lava : findLava(sponge)) {
            BlockState state = lava.getState();
            state.setType(Material.AIR);
            dry.add(state);
        }
        if (dry.isEmpty()) {
            return;
        }
        // Other plugins may protect the lava, like they do with water
        SpongeAbsorbEvent event = new SpongeAbsorbEvent(sponge, dry);
        getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        event.getBlocks().forEach(state -> state.update(true));
        sponge.setType(Material.WET_SPONGE);
        sponge.getWorld().playSound(sponge.getLocation(), Sound.BLOCK_LAVA_EXTINGUISH, 1, 1);
    }

    /** The lava that touches the sponge directly or through other lava. */
    static Set<Block> findLava(Block sponge) {
        Set<Block> found = new LinkedHashSet<>();
        List<Block> edge = List.of(sponge);
        for (int step = 0; step < STEPS; step++) {
            List<Block> next = new ArrayList<>();
            for (Block block : edge) {
                for (BlockFace side : SIDES) {
                    Block neighbor = block.getRelative(side);
                    if (found.size() < MOST_BLOCKS && neighbor.getType() == Material.LAVA && found.add(neighbor)) {
                        next.add(neighbor);
                    }
                }
            }
            edge = next;
        }
        return found;
    }
}
