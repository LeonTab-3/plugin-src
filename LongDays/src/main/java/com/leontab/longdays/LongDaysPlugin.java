package com.leontab.longdays;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class LongDaysPlugin extends JavaPlugin {

    private static final int NIGHT_START = 12_000;
    private static final int NORMAL_MINUTES = 10;

    private final Map<World, Double> parts = new HashMap<>();
    private double daySpeed;
    private double nightSpeed;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        daySpeed = speedOf(getConfig().getDouble("day", 20));
        nightSpeed = speedOf(getConfig().getDouble("night", 7));
        getServer().getScheduler().runTaskTimer(this, this::tick, 1, 1);
    }

    /** How many ticks of the sun belong to one real tick. */
    static double speedOf(double minutes) {
        return NORMAL_MINUTES / Math.max(0.5, Math.min(1000, minutes));
    }

    /** The server still moves the sun by one tick itself. Without that nobody could sleep through the night. */
    void tick() {
        for (String name : getConfig().getStringList("worlds")) {
            World world = Bukkit.getWorld(name);
            // Someone may have stopped the time on purpose
            if (world == null || Boolean.FALSE.equals(world.getGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE))) {
                continue;
            }
            double sum = parts.getOrDefault(world, 0.0) + (world.getTime() < NIGHT_START ? daySpeed : nightSpeed) - 1;
            long whole = (long) Math.floor(sum);
            if (whole != 0) {
                world.setFullTime(Math.max(0, world.getFullTime() + whole));
            }
            parts.put(world, sum - whole);
        }
    }
}
