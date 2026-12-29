package com.leontab.elytrarace;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/** The yaw says from which side players fly through it. */
record Ring(String world, double x, double y, double z, float yaw) {

    static Ring of(Location location) {
        return new Ring(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw());
    }

    static Ring parse(String text) {
        String[] parts = text.split(";");
        return new Ring(parts[0], Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                Double.parseDouble(parts[3]), Float.parseFloat(parts[4]));
    }

    @Override
    public String toString() {
        return world + ";" + x + ";" + y + ";" + z + ";" + yaw;
    }

    /** Fast players fly several blocks at once, so this looks at the whole way and not only at its end. */
    boolean isPassed(Location from, Location to, double radius) {
        if (!to.getWorld().getName().equals(world)) {
            return false;
        }
        Vector middle = new Vector(x, y, z);
        Vector way = to.toVector().subtract(from.toVector());
        double length = way.lengthSquared();
        double part = length == 0 ? 0 : middle.clone().subtract(from.toVector()).dot(way) / length;
        Vector nearest = from.toVector().add(way.multiply(Math.max(0, Math.min(1, part))));
        return nearest.distanceSquared(middle) <= radius * radius;
    }

    /** Points on the edge of the ring. */
    List<Location> edge(World loaded, double radius, int count) {
        double side = Math.toRadians(yaw);
        List<Location> points = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            double across = Math.cos(angle) * radius;
            points.add(new Location(loaded, x + Math.cos(side) * across, y + Math.sin(angle) * radius,
                    z + Math.sin(side) * across));
        }
        return points;
    }
}
