package com.leontab.commandplanner;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CommandPlannerPlugin extends JavaPlugin {

    record Plan(int minuteOfDay, int every, String command) {
    }

    private final List<Plan> plans = new ArrayList<>();
    private long minutes;
    private int lastMinute = -1;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String line : getConfig().getStringList("commands")) {
            Plan plan = parse(line);
            if (plan == null) {
                getLogger().warning("The line \"" + line + "\" in the config.yml is wrong.");
            } else {
                plans.add(plan);
            }
        }
        getServer().getScheduler().runTaskTimer(this, () -> {
            LocalTime now = LocalTime.now();
            int minute = now.getHour() * 60 + now.getMinute();
            // The clock is checked more often than once a minute, so no minute is missed
            if (minute != lastMinute) {
                lastMinute = minute;
                minutes++;
                due(minute, minutes).forEach(command -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
            }
        }, 200, 200);
    }

    static Plan parse(String line) {
        String[] parts = line.trim().split(" ", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            return null;
        }
        String command = parts[1].trim().replaceFirst("^/", "");
        if (parts[0].matches("([01]?[0-9]|2[0-3]):[0-5][0-9]")) {
            String[] time = parts[0].split(":");
            return new Plan(Integer.parseInt(time[0]) * 60 + Integer.parseInt(time[1]), 0, command);
        }
        return parts[0].matches("[1-9][0-9]{0,5}m")
                ? new Plan(-1, Integer.parseInt(parts[0].substring(0, parts[0].length() - 1)), command) : null;
    }

    /** Returns the commands for this minute. The second number counts the minutes since the start. */
    List<String> due(int minuteOfDay, long sinceStart) {
        return plans.stream().filter(plan -> plan.every > 0 ? sinceStart % plan.every == 0
                : plan.minuteOfDay == minuteOfDay).map(Plan::command).toList();
    }
}
