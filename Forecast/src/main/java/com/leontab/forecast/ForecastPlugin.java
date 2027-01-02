package com.leontab.forecast;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class ForecastPlugin extends JavaPlugin {

    private static final List<String> MOONS = List.of("full moon", "waning gibbous", "last quarter", "waning crescent",
            "new moon", "waxing crescent", "first quarter", "waxing gibbous");

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        World world = sender instanceof Player player ? player.getWorld() : getServer().getWorlds().get(0);
        if (world.getEnvironment() != World.Environment.NORMAL) {
            sender.sendMessage(ChatColor.YELLOW + "There is no weather in this world.");
            return true;
        }
        sender.sendMessage(ChatColor.GOLD + "Forecast for " + world.getName());
        sender.sendMessage(ChatColor.AQUA + weather(world));
        sender.sendMessage(ChatColor.YELLOW + sun(world.getTime()));
        sender.sendMessage(ChatColor.GRAY + "Moon: " + moon(world.getFullTime()));
        return true;
    }

    private static String weather(World world) {
        if (!world.hasStorm()) {
            int ticks = Math.max(world.getWeatherDuration(), world.getClearWeatherDuration());
            return "The sky is clear. Rain comes in " + minutes(ticks) + ".";
        }
        return (world.isThundering() ? "A thunderstorm is over us" : "It is raining") + ". It ends in "
                + minutes(world.getWeatherDuration()) + ".";
    }

    /** Monsters come out at about 13000 and burn at about 23500. */
    static String sun(long time) {
        return time < 13000 || time >= 23500 ? "The night begins in " + minutes((13000 - time + 24000) % 24000) + "."
                : "The sun rises in " + minutes(23500 - time) + ".";
    }

    static String moon(long fullTime) {
        return MOONS.get((int) Math.floorMod(fullTime / 24000, 8L));
    }

    static String minutes(long ticks) {
        long minutes = Math.max(1, Math.round(ticks / 1200.0));
        return minutes == 1 ? "about a minute" : "about " + minutes + " minutes";
    }
}
