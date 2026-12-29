package com.leontab.horsestats;

import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Camel;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class HorseStatsPlugin extends JavaPlugin {

    private static final double BLOCKS_PER_SECOND = 42.16; // For a speed of 1

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can ride a horse.");
            return true;
        }
        // Camels are horses for the server, but they do not jump like one
        if (!(player.getVehicle() instanceof AbstractHorse horse) || horse instanceof Camel) {
            player.sendMessage(ChatColor.RED + "Sit on a horse, donkey or mule first.");
            return true;
        }
        double speed = horse.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).getBaseValue();
        double jump = horse.getJumpStrength();
        double health = horse.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
        player.sendMessage(ChatColor.GOLD + (horse.getCustomName() == null ? "Your horse" : horse.getCustomName())
                + ChatColor.GOLD + ":");
        // The smallest and the largest value that a wild horse can have
        player.sendMessage(line("Speed", speed * BLOCKS_PER_SECOND, "blocks per second",
                percent(speed, 0.1125, 0.3375)));
        player.sendMessage(line("Jump", jumpHeight(jump), "blocks", percent(jump, 0.4, 1)));
        player.sendMessage(line("Health", health / 2, "hearts", percent(health, 15, 30)));
        return true;
    }

    /** How many blocks high a horse jumps with this strength. The numbers come from the Minecraft Wiki. */
    static double jumpHeight(double strength) {
        return Math.max(0, -0.1817584952 * Math.pow(strength, 3) + 3.689713992 * Math.pow(strength, 2)
                + 2.128599134 * strength - 0.343930367);
    }

    static int percent(double value, double worst, double best) {
        return (int) Math.round(Math.max(0, Math.min(1, (value - worst) / (best - worst))) * 100);
    }

    private static String line(String name, double value, String unit, int percent) {
        ChatColor color = percent >= 75 ? ChatColor.GREEN : percent >= 40 ? ChatColor.YELLOW : ChatColor.RED;
        return ChatColor.GRAY + name + ": " + ChatColor.WHITE + String.format(Locale.ROOT, "%.1f", value) + " " + unit
                + " " + color + "(" + percent + "%)";
    }
}
