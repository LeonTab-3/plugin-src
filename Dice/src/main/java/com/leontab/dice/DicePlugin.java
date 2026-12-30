package com.leontab.dice;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class DicePlugin extends JavaPlugin {

    private static final Pattern FORMAT = Pattern.compile("([1-9][0-9]?)?(?:d([1-9][0-9]{0,3}))?");
    private static final int MAX_DICE = 20;

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    /** Reads "3", "d20" or "2d20". Returns the amount and the sides, or null. */
    static int[] read(String text) {
        Matcher matcher = FORMAT.matcher(text.toLowerCase(Locale.ROOT));
        if (text.isEmpty() || !matcher.matches()) {
            return null;
        }
        int amount = matcher.group(1) == null ? 1 : Integer.parseInt(matcher.group(1));
        int sides = matcher.group(2) == null ? 6 : Integer.parseInt(matcher.group(2));
        return amount > MAX_DICE || sides < 2 ? null : new int[]{amount, sides};
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        int[] dice = args.length > 1 ? null : read(args.length == 0 ? "1" : args[0]);
        if (dice == null) {
            return false;
        }
        int[] numbers = ThreadLocalRandom.current().ints(dice[0], 1, dice[1] + 1).toArray();
        String all = IntStream.of(numbers).mapToObj(String::valueOf).collect(Collectors.joining(" + "));
        String text = ChatColor.AQUA + sender.getName() + " rolls " + dice[0] + "d" + dice[1] + ": " + ChatColor.WHITE
                + all + (numbers.length > 1 ? " = " + IntStream.of(numbers).sum() : "");
        double radius = getConfig().getDouble("radius", 50);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!(sender instanceof Player roller) || radius <= 0 || roller.getWorld().equals(player.getWorld())
                    && roller.getLocation().distanceSquared(player.getLocation()) <= radius * radius) {
                player.sendMessage(text);
            }
        }
        return true;
    }
}
