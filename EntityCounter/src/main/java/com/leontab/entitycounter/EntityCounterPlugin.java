package com.leontab.entitycounter;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EntityCounterPlugin extends JavaPlugin {

    private static void show(CommandSender sender, Map<String, Integer> counts) {
        counts.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(5)
                .forEach(entry -> sender.sendMessage(ChatColor.YELLOW + entry.getKey() + ": " + ChatColor.WHITE
                        + entry.getValue()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        World world = sender instanceof Player player ? player.getWorld() : Bukkit.getWorlds().get(0);
        String kind = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        Map<String, Integer> kinds = new HashMap<>();
        Map<String, Integer> chunks = new HashMap<>();
        for (Entity entity : world.getEntities()) {
            String name = entity.getType().name().toLowerCase(Locale.ROOT);
            if (kind.isEmpty() || name.equals(kind)) {
                Location location = entity.getLocation();
                kinds.merge(name, 1, Integer::sum);
                chunks.merge("x " + ((location.getBlockX() >> 4) * 16 + 8) + ", z "
                        + ((location.getBlockZ() >> 4) * 16 + 8), 1, Integer::sum);
            }
        }
        int total = kinds.values().stream().mapToInt(Integer::intValue).sum();
        sender.sendMessage(ChatColor.GOLD + "" + total + (kind.isEmpty() ? " entities" : " " + kind) + " in "
                + world.getName());
        if (kind.isEmpty()) {
            show(sender, kinds);
        }
        if (total > 0) {
            sender.sendMessage(ChatColor.GOLD + "The fullest places:");
            show(sender, chunks);
        }
        return true;
    }
}
