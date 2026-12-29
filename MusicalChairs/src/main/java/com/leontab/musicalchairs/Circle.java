package com.leontab.musicalchairs;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.List;

/** The places for the chairs: a circle on flat ground. */
class Circle {

    static final Material CHAIR = Material.OAK_STAIRS;

    private final Block middle; // The block at the feet of the player who started the game
    private final List<Block> chairs = new ArrayList<>();

    Circle(Block middle) {
        this.middle = middle;
    }

    static int radiusFor(int count) {
        return Math.max(3, (int) Math.ceil(count * 2 / (2 * Math.PI)));
    }

    private Block place(int index, int count, int radius) {
        double angle = 2 * Math.PI * index / count;
        return middle.getRelative((int) Math.round(Math.cos(angle) * radius), 0,
                (int) Math.round(Math.sin(angle) * radius));
    }

    /** Checks that the whole area around the chairs is flat and empty. */
    boolean isFree(int count) {
        int radius = radiusFor(count);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Block block = middle.getRelative(x, 0, z);
                if (!block.getType().isAir() || !block.getRelative(BlockFace.UP).getType().isAir()
                        || !block.getRelative(BlockFace.DOWN).getType().isSolid()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Removes the old chairs. Places where somebody built something in the meantime are left out. */
    void build(int count) {
        clear();
        int radius = radiusFor(count);
        for (int i = 0; i < count; i++) {
            Block block = place(i, count, radius);
            if (block.getType().isAir()) {
                block.setType(CHAIR);
                chairs.add(block);
            }
        }
    }

    void clear() {
        for (Block chair : chairs) {
            if (chair.getType() == CHAIR) {
                chair.setType(Material.AIR);
            }
        }
        chairs.clear();
    }

    List<Block> chairs() {
        return List.copyOf(chairs);
    }

    boolean isChair(Block block) {
        return chairs.contains(block);
    }

    boolean isNear(Location location) {
        return location.getWorld().equals(middle.getWorld()) && location.distance(middle.getLocation()) <= 30;
    }
}
