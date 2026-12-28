package com.leontab.spleef;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/** A round floor of snow with nothing but air above and below it. */
class Arena {

    private static final Material FLOOR = Material.SNOW_BLOCK;
    /** Players who fall this far are out. */
    static final int DEPTH = 4;
    private static final int HEIGHT = 3;

    private final Location middle; // The middle block of the floor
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

    /** Checks that building the floor would not destroy anything. */
    boolean isFree() {
        for (int y = -DEPTH; y <= HEIGHT; y++) {
            for (Block block : layer(y)) {
                if (!block.getType().isAir() && !(y == 0 && block.getType() == FLOOR)) {
                    return false;
                }
            }
        }
        return true;
    }

    void buildFloor() {
        layer(0).forEach(block -> block.setType(FLOOR));
    }

    boolean isFloor(Block block) {
        int x = block.getX() - middle.getBlockX();
        int z = block.getZ() - middle.getBlockZ();
        return block.getWorld().equals(middle.getWorld()) && block.getY() == middle.getBlockY()
                && x * x + z * z <= radius * radius;
    }

    boolean isOut(Location location) {
        return !location.getWorld().equals(middle.getWorld()) || location.getY() < middle.getBlockY() - 1.5;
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
