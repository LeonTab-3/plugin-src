package com.leontab.blockparty;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A round, colorful floor with nothing but air above and below it. */
class Arena {

    static final List<Material> COLORS = List.of(Material.RED_WOOL, Material.ORANGE_WOOL, Material.YELLOW_WOOL,
            Material.LIME_WOOL, Material.LIGHT_BLUE_WOOL, Material.PURPLE_WOOL, Material.WHITE_WOOL,
            Material.BLACK_WOOL);
    /** Players who fall this far are out. */
    static final int DEPTH = 4;
    private static final int HEIGHT = 3;

    private final Location middle; // The middle block of the floor
    private final int radius;
    private final Random random = new Random();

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
                if (!block.getType().isAir() && !(y == 0 && COLORS.contains(block.getType()))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Every block gets a random color, but there is at least one of the given color. */
    void buildFloor(Material needed) {
        List<Block> floor = layer(0);
        floor.forEach(block -> block.setType(COLORS.get(random.nextInt(COLORS.size()))));
        floor.get(random.nextInt(floor.size())).setType(needed);
    }

    void removeOtherColors(Material color) {
        for (Block block : layer(0)) {
            if (block.getType() != color) {
                block.setType(Material.AIR);
            }
        }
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
