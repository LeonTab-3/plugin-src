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

    @Override
    public void onDisable() {
        for (World world : parts.keySet()) {
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        }
    }

    /** How many ticks of the sun belong to one real tick. */
    static double speedOf(double minutes) {
        return NORMAL_MINUTES / Math.max(0.5, Math.min(1000, minutes));
    }

    private void tick() {
        for (String name : getConfig().getStringList("worlds")) {
            World world = Bukkit.getWorld(name);
            if (world == null) {
                continue;
            }
            if (!parts.containsKey(world)) {
                if (Boolean.FALSE.equals(world.getGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE))) {
                    continue; // Someone stopped the time on purpose
                }
                world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            }
            double sum = parts.getOrDefault(world, 0.0) + (world.getTime() < NIGHT_START ? daySpeed : nightSpeed);
            long whole = (long) sum;
            if (whole > 0) {
                world.setFullTime(world.getFullTime() + whole);
            }
            parts.put(world, sum - whole);
        }
    }
}
