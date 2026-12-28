package com.leontab.parkour;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** One parkour. The points are the blocks in which the feet of the players are. */
class Course {

    /** A block. The world is stored by name, because it may not be loaded yet. */
    record Point(String world, int x, int y, int z) {

        static Point of(Location location) {
            return new Point(location.getWorld().getName(), location.getBlockX(), location.getBlockY(),
                    location.getBlockZ());
        }

        static Point parse(String text) {
            // The name of the world comes last, because it may contain any character
            String[] parts = text.split(";", 4);
            return new Point(parts[3], Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]));
        }

        @Override
        public String toString() {
            return x + ";" + y + ";" + z + ";" + world;
        }
    }

    final String name;
    Point start;
    Point finish;
    final List<Point> checkpoints = new ArrayList<>();
    final Map<UUID, Long> bestMillis = new HashMap<>();

    Course(String name) {
        this.name = name;
    }

    boolean isReady() {
        return start != null && finish != null;
    }

    List<Map.Entry<UUID, Long>> top(int count) {
        return bestMillis.entrySet().stream().sorted(Map.Entry.comparingByValue()).limit(count).toList();
    }

    static String format(long millis) {
        return String.format(Locale.ROOT, "%d:%02d.%03d", millis / 60_000, millis / 1000 % 60, millis % 1000);
    }
}
