package com.leontab.mines;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/** A square hole that is full of ore. The world is stored by name, because it may be loaded later. */
record Mine(String world, int x, int z, int top, int radius, int depth) {

    int size() {
        return (2 * radius + 1) * (2 * radius + 1) * depth;
    }

    boolean contains(Location location) {
        return location.getWorld().getName().equals(world) && contains(location.getBlockX(), location.getBlockY(),
                location.getBlockZ());
    }

    private boolean contains(int blockX, int blockY, int blockZ) {
        return Math.abs(blockX - x) <= radius && Math.abs(blockZ - z) <= radius && blockY <= top
                && blockY > top - depth;
    }

    boolean overlaps(Mine other) {
        return world.equals(other.world) && Math.abs(x - other.x) <= radius + other.radius
                && Math.abs(z - other.z) <= radius + other.radius && top > other.top - other.depth
                && other.top > top - depth;
    }

    List<Block> blocks(World loaded) {
        List<Block> blocks = new ArrayList<>(size());
        for (int blockY = top; blockY > top - depth; blockY--) {
            for (int blockX = x - radius; blockX <= x + radius; blockX++) {
                for (int blockZ = z - radius; blockZ <= z + radius; blockZ++) {
                    blocks.add(loaded.getBlockAt(blockX, blockY, blockZ));
                }
            }
        }
        return blocks;
    }
}
