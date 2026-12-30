package com.leontab.lovemeter;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Random;

public class LoveMeterPlugin extends JavaPlugin {

    private static final String[] TEXTS = {"Better stay on different continents.", "Good neighbors, nothing more.",
            "There is something in the air.", "A great team!", "When is the wedding?"};

    /** From 0 to 100. The order of the names does not matter, and the answer never changes. */
    static int percent(String one, String two) {
        String first = one.toLowerCase(Locale.ROOT);
        String second = two.toLowerCase(Locale.ROOT);
        String both = first.compareTo(second) < 0 ? first + "+" + second : second + "+" + first;
        return new Random(both.hashCode() * 31L + 7).nextInt(101);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args.length > 2 || args.length == 1 && !(sender instanceof Player)) {
            return false;
        }
        String one = args.length == 2 ? args[0] : sender.getName();
        String two = args[args.length - 1];
        // Only names, so nobody can send colors or whole texts this way
        if (!one.matches("\\w{1,16}") || !two.matches("\\w{1,16}")) {
            sender.sendMessage(ChatColor.RED + "Use the names of players.");
            return true;
        }
        int percent = percent(one, two);
        int hearts = Math.round(percent / 10f);
        sender.sendMessage(ChatColor.LIGHT_PURPLE + one + " + " + two + ": " + percent + "%");
        sender.sendMessage(ChatColor.RED + "❤".repeat(hearts) + ChatColor.DARK_GRAY + "❤".repeat(10 - hearts)
                + ChatColor.WHITE + " " + TEXTS[Math.min(TEXTS.length - 1, percent / 20)]);
        return true;
    }
}
