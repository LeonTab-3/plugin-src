package com.leontab.roleplay;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class RolePlayPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can play a role.");
            return true;
        }
        if (args.length == 0) {
            return false;
        }
        String text = String.join(" ", args);
        String name = player.getName();
        double radius = getConfig().getDouble("radius", 30);
        switch (command.getName()) {
            case "act" -> send(player, radius, ChatColor.LIGHT_PURPLE + "* " + name + " " + text);
            case "describe" -> send(player, radius, ChatColor.AQUA + "* " + text + " (" + name + ")");
            case "attempt" -> {
                boolean works = ThreadLocalRandom.current().nextBoolean();
                send(player, radius, ChatColor.LIGHT_PURPLE + "* " + name + " tries to " + text + ": "
                        + (works ? ChatColor.GREEN + "it works" : ChatColor.RED + "it fails"));
            }
            default -> send(player, getConfig().getDouble("whisper-radius", 4),
                    ChatColor.GRAY + "" + ChatColor.ITALIC + name + " whispers: " + text);
        }
        return true;
    }

    private static void send(Player player, double radius, String text) {
        for (Player other : player.getWorld().getPlayers()) {
            if (other.getLocation().distanceSquared(player.getLocation()) <= radius * radius) {
                other.sendMessage(text);
            }
        }
    }
}
