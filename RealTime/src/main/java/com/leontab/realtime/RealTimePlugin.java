package com.leontab.realtime;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneId;

public class RealTimePlugin extends JavaPlugin {

    private static final int UPDATE_TICKS = 100;

    private ZoneId zone;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            zone = ZoneId.of(getConfig().getString("time-zone", "UTC"));
        } catch (DateTimeException e) {
            getLogger().warning("This time zone does not exist, so UTC is used: " + getConfig().getString("time-zone"));
            zone = ZoneId.of("UTC");
        }
        if (getConfig().getBoolean("enabled")) {
            getServer().getScheduler().runTaskTimer(this, this::update, 1, UPDATE_TICKS);
        }
    }

    /** In the game the day begins at six in the morning. */
    static long ticksOf(LocalTime time) {
        return Math.floorMod(time.toSecondOfDay() * 1000L / 3600 - 6000, 24_000L);
    }

    private void update() {
        long time = ticksOf(LocalTime.now(zone));
        for (String name : getConfig().getStringList("worlds")) {
            World world = Bukkit.getWorld(name);
            if (world != null) {
                world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
                // setTime would go to the next day every time, so nobody could use the moon
                world.setTime(time);
            }
        }
    }
}
