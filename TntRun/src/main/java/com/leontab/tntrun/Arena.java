package com.leontab.tntrun;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/** Three round floors above each other with nothing but air around them. */
class Arena {

    private static final Material FLOOR = Material.RED_TERRACOTTA;
    private static final int FLOORS = 3;
    /** How many blocks lie between one floor and the next. */
    private static final int GAP = 6;
    private static final int LOWEST = -GAP * (FLOORS - 1);
    /** The free blocks that are needed below the lowest floor. */
    static final int DEPTH = 4 - LOWEST;
    static final int HEIGHT = 3;

    private final Location middle; // The middle block of the highest floor
    private final int radius;

    Arena(Location middle, int radius) {
        this.middle = middle.getBlock().getLocation();
        this.radius = radius;
    }

    private List<Block> layer(int y) {
        List<Block> blocks = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius) {
                    blocks.add(middle.getBlock().getRelative(x, y, z));
                }
            }
        }
        return blocks;
    }

    private static boolean isFloorLevel(int y) {
        return y <= 0 && y >= LOWEST && y % GAP == 0;
    }

    boolean fitsIntoWorld() {
        return middle.getBlockY() - DEPTH >= middle.getWorld().getMinHeight()
                && middle.getBlockY() + HEIGHT < middle.getWorld().getMaxHeight();
    }

    /** Checks that building the floors would not destroy anything. */
    boolean isFree() {
        for (int y = -DEPTH; y <= HEIGHT; y++) {
            for (Block block : layer(y)) {
                if (!block.getType().isAir() && !(isFloorLevel(y) && block.getType() == FLOOR)) {
                    return false;
                }
            }
        }
        return true;
    }

    void buildFloors() {
        for (int y = 0; y >= LOWEST; y -= GAP) {
            layer(y).forEach(block -> block.setType(FLOOR));
        }
    }

    boolean isFloor(Block block) {
        int x = block.getX() - middle.getBlockX();
        int z = block.getZ() - middle.getBlockZ();
        return block.getWorld().equals(middle.getWorld()) && isFloorLevel(block.getY() - middle.getBlockY())
                && x * x + z * z <= radius * radius;
    }

    boolean isOut(Location location) {
        return !location.getWorld().equals(middle.getWorld())
                || location.getY() < middle.getBlockY() + LOWEST - 1.5;
    }

    /** The players start in a circle, looking at the middle. */
    Location startOf(int index, int count) {
        double angle = 2 * Math.PI * index / count;
        double distance = radius * 0.7;
        Location start = middle.clone().add(0.5 + Math.cos(angle) * distance, 1, 0.5 + Math.sin(angle) * distance);
        start.setDirection(middle.clone().add(0.5, 1, 0.5).subtract(start).toVector());
        return start;
    }
}
