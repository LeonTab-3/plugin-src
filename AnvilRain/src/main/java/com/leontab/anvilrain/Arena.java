package com.leontab.anvilrain;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A round floor with nothing but air above and below it. */
class Arena {

    static final Material FLOOR = Material.POLISHED_ANDESITE;
    /** Players who fall this far are out. */
    static final int DEPTH = 4;
    static final int HEIGHT = 16;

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

    void build() {
        layer(0).forEach(block -> block.setType(FLOOR));
    }

    Location randomPlace(Random random) {
        List<Block> floor = layer(0);
        return floor.get(random.nextInt(floor.size())).getLocation();
    }

    /** Where an anvil has to start to fall on this place. */
    Location above(Location place) {
        return new Location(middle.getWorld(), place.getBlockX() + 0.5, middle.getBlockY() + HEIGHT,
                place.getBlockZ() + 0.5);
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
        double distance = radius * 0.6;
        Location start = middle.clone().add(0.5 + Math.cos(angle) * distance, 1, 0.5 + Math.sin(angle) * distance);
        start.setDirection(middle.clone().add(0.5, 1, 0.5).subtract(start).toVector());
        return start;
    }
}
