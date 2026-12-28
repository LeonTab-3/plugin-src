package com.leontab.deathchest;

import org.bukkit.block.Block;

record BlockKey(String world, int x, int y, int z) {

    static BlockKey of(Block block) {
        return new BlockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    @Override
    public String toString() {
        return x + " " + y + " " + z + " (" + world + ")";
    }
}
