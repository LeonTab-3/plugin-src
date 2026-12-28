package com.leontab.homes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

/** The world is kept by name, because it may not be loaded. */
record Home(String world, double x, double y, double z, float yaw, float pitch) {

    static Home of(Location location) {
        return new Home(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());
    }

    /** Returns null when the world does not exist right now. */
    Location toLocation() {
        World loaded = Bukkit.getWorld(world);
        return loaded == null ? null : new Location(loaded, x, y, z, yaw, pitch);
    }
}
