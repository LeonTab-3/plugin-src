package com.leontab.zipline;

import org.bukkit.util.Vector;

import java.util.Arrays;

/** A rope between the tops of two fences. The first one is never lower than the second one. */
record Line(String world, Vector top, Vector bottom) {

    /** Expects the lower corners of the two blocks. */
    static Line between(String world, Vector first, Vector second) {
        return first.getY() >= second.getY() ? new Line(world, first, second) : new Line(world, second, first);
    }

    static Line parse(String text) {
        String[] parts = text.split(";");
        int[] numbers = Arrays.stream(parts, 1, 7).mapToInt(Integer::parseInt).toArray();
        return new Line(parts[0], new Vector(numbers[0], numbers[1], numbers[2]),
                new Vector(numbers[3], numbers[4], numbers[5]));
    }

    @Override
    public String toString() {
        return world + ";" + top.getBlockX() + ";" + top.getBlockY() + ";" + top.getBlockZ() + ";"
                + bottom.getBlockX() + ";" + bottom.getBlockY() + ";" + bottom.getBlockZ();
    }

    double length() {
        return top.distance(bottom);
    }

    /** How far it goes to the side. */
    double width() {
        return Math.hypot(top.getX() - bottom.getX(), top.getZ() - bottom.getZ());
    }

    /** The place on the rope after this many blocks. Fences are half a block higher than they look. */
    Vector at(double distance) {
        double part = Math.max(0, Math.min(1, distance / length()));
        return bottom.clone().subtract(top).multiply(part).add(top).add(new Vector(0.5, 1.5, 0.5));
    }
}
