package com.leontab.colorwar;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

/** A square floor that starts white, with nothing but air above it. */
class Arena {

    private static final Material UNPAINTED = Material.WHITE_CONCRETE;
    private static final int HEIGHT = 3;

    private final Block middle; // The middle block of the floor
    private final int radius;

    Arena(Block middle, int radius) {
        this.middle = middle;
        this.radius = radius;
    }

    private List<Block> layer(int y) {
        List<Block> blocks = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                blocks.add(middle.getRelative(x, y, z));
            }
        }
        return blocks;
    }

    private static boolean isPaint(Material type) {
        return type == UNPAINTED || type == Team.RED.floor || type == Team.BLUE.floor;
    }

    /** Checks that building the floor would not destroy anything. */
    boolean isFree() {
        for (int y = 0; y <= HEIGHT; y++) {
            for (Block block : layer(y)) {
                if (!block.getType().isAir() && !(y == 0 && isPaint(block.getType()))) {
                    return false;
                }
            }
        }
        return true;
    }

    void clean() {
        layer(0).forEach(block -> block.setType(UNPAINTED));
    }

    boolean isFloor(Block block) {
        return block.getWorld().equals(middle.getWorld()) && block.getY() == middle.getY()
                && Math.abs(block.getX() - middle.getX()) <= radius
                && Math.abs(block.getZ() - middle.getZ()) <= radius;
    }

    void paint(Block block, Team team) {
        if (isFloor(block) && block.getType() != team.floor) {
            block.setType(team.floor);
        }
    }

    int count(Team team) {
        return (int) layer(0).stream().filter(block -> block.getType() == team.floor).count();
    }

    /** Next to the floor is fine, because players can jump back, but not below it. */
    boolean isOut(Location location) {
        return !location.getWorld().equals(middle.getWorld()) || location.getY() < middle.getY() - 1
                || Math.abs(location.getX() - middle.getX()) > radius + 10
                || Math.abs(location.getZ() - middle.getZ()) > radius + 10;
    }

    /** The teams start on opposite sides and look at each other. */
    Location startOf(Team team) {
        int side = team == Team.RED ? -1 : 1;
        return new Location(middle.getWorld(), middle.getX() + 0.5 + side * (radius - 1), middle.getY() + 1,
                middle.getZ() + 0.5, side * 90, 0);
    }
}
