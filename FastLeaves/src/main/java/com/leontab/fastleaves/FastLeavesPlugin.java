package com.leontab.fastleaves;

import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

public class FastLeavesPlugin extends JavaPlugin implements Listener {

    private static final BlockFace[] SIDES = {BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST,
            BlockFace.SOUTH, BlockFace.WEST};
    private static final int STEPS = 6; // Leaves live up to six blocks away from a log
    private static final int FREE = 7; // The distance of leaves without a log
    private static final int WAIT_TICKS = 20; // The server needs some ticks to update the distances
    private static final int FALL_TICKS = 40;

    private final Random random = new Random();
    private final Set<Block> waiting = new HashSet<>();
    private boolean falling;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (Tag.LOGS.isTagged(event.getBlock().getType())) {
            checkSoon(event.getBlock());
        }
    }

    // Also helps when the tree was destroyed in another way
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDecay(LeavesDecayEvent event) {
        if (!falling) {
            checkSoon(event.getBlock());
        }
    }

    private void checkSoon(Block block) {
        if (waiting.isEmpty()) {
            getServer().getScheduler().runTaskLater(this, this::check, WAIT_TICKS);
        }
        waiting.add(block);
    }

    private void check() {
        Set<Block> leaves = new HashSet<>();
        for (Block start : waiting) {
            leaves.addAll(connected(start, STEPS, block -> block.getBlockData() instanceof Leaves));
        }
        waiting.clear();
        for (Block leaf : leaves) {
            if (isFree(leaf)) {
                getServer().getScheduler().runTaskLater(this, () -> fall(leaf), 1 + random.nextInt(FALL_TICKS));
            }
        }
    }

    private static boolean isFree(Block block) {
        return block.getBlockData() instanceof Leaves leaves && !leaves.isPersistent() && leaves.getDistance() >= FREE;
    }

    private void fall(Block block) {
        if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4) || !isFree(block)) {
            return; // Somebody placed a new log in the meantime
        }
        LeavesDecayEvent event = new LeavesDecayEvent(block);
        falling = true;
        try {
            getServer().getPluginManager().callEvent(event);
        } finally {
            falling = false;
        }
        if (!event.isCancelled()) {
            block.breakNaturally();
        }
    }

    /** All matching blocks that touch the start directly or through each other, at most this many steps away. */
    static Set<Block> connected(Block start, int steps, Predicate<Block> matches) {
        Set<Block> found = new HashSet<>();
        List<Block> edge = List.of(start);
        for (int step = 0; step < steps; step++) {
            List<Block> next = new ArrayList<>();
            for (Block block : edge) {
                for (BlockFace side : SIDES) {
                    Block neighbor = block.getRelative(side);
                    if (!found.contains(neighbor) && neighbor.getWorld().isChunkLoaded(neighbor.getX() >> 4,
                            neighbor.getZ() >> 4) && matches.test(neighbor)) {
                        found.add(neighbor);
                        next.add(neighbor);
                    }
                }
            }
            edge = next;
        }
        return found;
    }
}
