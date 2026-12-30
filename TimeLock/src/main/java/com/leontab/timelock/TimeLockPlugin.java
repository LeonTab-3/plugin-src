package com.leontab.timelock;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Map;

public class TimeLockPlugin extends JavaPlugin {

    private static final Map<String, Long> TIMES = Map.of("day", 1000L, "noon", 6000L, "night", 18_000L);

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String word = args.length == 1 ? args[0].toLowerCase(Locale.ROOT) : "";
        World world = sender instanceof Player player ? player.getWorld() : Bukkit.getWorlds().get(0);
        if (TIMES.containsKey(word)) {
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            world.setTime(TIMES.get(word));
            sender.sendMessage(ChatColor.GREEN + "It stays " + word + " in " + world.getName() + ".");
        } else if (word.equals("sun")) {
            world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            world.setStorm(false);
            world.setThundering(false);
            sender.sendMessage(ChatColor.GREEN + "It does not rain anymore in " + world.getName() + ".");
        } else if (word.equals("off")) {
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
            world.setGameRule(GameRule.DO_WEATHER_CYCLE, true);
            sender.sendMessage(ChatColor.YELLOW + "Time and weather change again.");
        } else {
            return false;
        }
        return true;
    }
}
