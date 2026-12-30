package com.leontab.playerinfo;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class PlayerInfoPlugin extends JavaPlugin {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        Player player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        Location place = player.getLocation();
        sender.sendMessage(ChatColor.GOLD + "=== " + player.getName() + " ===");
        line(sender, "Health", String.format(Locale.ROOT, "%.1f of %.1f", player.getHealth(),
                player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
        line(sender, "Food", player.getFoodLevel() + " of 20");
        line(sender, "Level", String.valueOf(player.getLevel()));
        line(sender, "Place", place.getBlockX() + ", " + place.getBlockY() + ", " + place.getBlockZ() + " in "
                + place.getWorld().getName());
        line(sender, "Game mode", player.getGameMode().name().toLowerCase(Locale.ROOT));
        line(sender, "Flying", player.isFlying() ? "yes" : player.getAllowFlight() ? "allowed" : "no");
        line(sender, "Operator", player.isOp() ? "yes" : "no");
        line(sender, "Ping", player.getPing() + " ms");
        List<String> effects = player.getActivePotionEffects().stream()
                .map(effect -> effect.getType().getKey().getKey() + " " + (effect.getAmplifier() + 1))
                .sorted().toList();
        line(sender, "Effects", effects.isEmpty() ? "none" : String.join(", ", effects));
        return true;
    }

    private static void line(CommandSender sender, String name, String value) {
        sender.sendMessage(ChatColor.YELLOW + name + ": " + ChatColor.WHITE + value);
    }
}
