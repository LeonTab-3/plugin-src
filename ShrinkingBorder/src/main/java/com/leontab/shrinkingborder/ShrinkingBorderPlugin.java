package com.leontab.shrinkingborder;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class ShrinkingBorderPlugin extends JavaPlugin {

    private WorldBorder border;
    private Location oldCenter;
    private double oldSize;
    private final List<BukkitTask> tasks = new ArrayList<>();

    @Override
    public void onDisable() {
        stop();
    }

    private boolean stop() {
        if (border == null) {
            return false;
        }
        tasks.forEach(BukkitTask::cancel);
        tasks.clear();
        border.setCenter(oldCenter);
        border.setSize(oldSize);
        border = null;
        return true;
    }

    private static double number(String text, double most) {
        return text.matches("[0-9]{1,7}") ? Math.min(most, Integer.parseInt(text)) : 0;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            sender.sendMessage(stop() ? ChatColor.YELLOW + "The border is like before."
                    : ChatColor.RED + "No border shrinks.");
            return true;
        }
        if (args.length != 3) {
            return false;
        }
        double from = number(args[0], 1_000_000);
        double to = number(args[1], 1_000_000);
        double minutes = number(args[2], 1440);
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a place for the middle.");
        } else if (to < 1 || from <= to || minutes < 1) {
            sender.sendMessage(ChatColor.RED
                    + "The second number has to be smaller than the first, and one minute is the"
                    + " least.");
        } else {
            stop();
            start(player.getLocation(), from, to, (int) minutes);
        }
        return true;
    }

    private void start(Location middle, double from, double to, int minutes) {
        World world = middle.getWorld();
        border = world.getWorldBorder();
        oldCenter = border.getCenter();
        oldSize = border.getSize();
        border.setCenter(middle);
        border.setSize(from);
        border.setSize(to, minutes * 60L);
        tell(world, "The border shrinks from " + (int) from + " to " + (int) to + " blocks in " + minutes
                + " minutes!");
        tasks.add(getServer().getScheduler().runTaskLater(this, () -> tell(world, "Half of the time is over."),
                minutes * 600L));
        tasks.add(getServer().getScheduler().runTaskLater(this, () -> tell(world, "The border stands still now."),
                minutes * 1200L));
    }

    private static void tell(World world, String text) {
        for (Player player : world.getPlayers()) {
            player.sendMessage(ChatColor.RED + text);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 0.7f);
        }
    }
}
