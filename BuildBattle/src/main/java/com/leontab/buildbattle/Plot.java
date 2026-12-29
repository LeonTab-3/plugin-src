package com.leontab.buildbattle;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/** The corner is the lowest block with the smallest x and z. Players build on top of the floor. */
record Plot(World world, int x, int y, int z, int size, int height) {

    static final int GAP = 5;

    /** All plots are in one row next to each other. */
    static Plot number(Location corner, int number, int size, int height) {
        return new Plot(corner.getWorld(), corner.getBlockX() + number * (size + GAP), corner.getBlockY(),
                corner.getBlockZ(), size, height);
    }

    /** Whether players may build here. The floor stays. */
    boolean contains(Block block) {
        return block.getWorld().equals(world) && block.getX() >= x && block.getX() < x + size
                && block.getZ() >= z && block.getZ() < z + size && block.getY() > y && block.getY() <= y + height;
    }

    /** Whether somebody is in the plot, or just a little next to it. */
    boolean isNear(Location location) {
        return location.getWorld().equals(world) && location.getX() >= x - 1 && location.getX() <= x + size + 1
                && location.getZ() >= z - 1 && location.getZ() <= z + size + 1
                && location.getY() >= y && location.getY() <= y + height + 3;
    }

    Location middle() {
        return new Location(world, x + size / 2.0, y + 1, z + size / 2.0);
    }

    List<Block> blocks() {
        List<Block> blocks = new ArrayList<>();
        for (int dy = 0; dy <= height; dy++) {
            for (int dx = 0; dx < size; dx++) {
                for (int dz = 0; dz < size; dz++) {
                    blocks.add(world.getBlockAt(x + dx, y + dy, z + dz));
                }
            }
        }
        return blocks;
    }

    /** Whether nothing is in the way. */
    boolean isFree() {
        return y > world.getMinHeight() && y + height < world.getMaxHeight()
                && blocks().stream().allMatch(block -> block.getType().isAir());
    }

    void prepare() {
        for (Block block : blocks()) {
            if (block.getY() == y) {
                block.setType(Material.WHITE_CONCRETE);
            }
        }
    }

    void clear() {
        // From the top to the bottom, so that nothing falls down as an item
        List<Block> blocks = blocks();
        for (int i = blocks.size() - 1; i >= 0; i--) {
            blocks.get(i).setType(Material.AIR, false);
        }
    }
}
