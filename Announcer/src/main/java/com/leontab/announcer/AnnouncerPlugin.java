package com.leontab.announcer;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public class AnnouncerPlugin extends JavaPlugin {

    private String prefix;
    private List<String> messages;
    private int next;
    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        start();
    }

    private void start() {
        if (task != null) {
            task.cancel();
        }
        prefix = getConfig().getString("prefix", "");
        messages = getConfig().getStringList("messages");
        next = 0;
        long interval = Math.max(1, getConfig().getInt("interval-minutes", 10)) * 1200L;
        task = getServer().getScheduler().runTaskTimer(this, this::showNext, interval, interval);
    }

    private void showNext() {
        // Without players, the messages would only fill the log
        if (!messages.isEmpty() && !Bukkit.getOnlinePlayers().isEmpty()) {
            announce(messages.get(next));
            next = (next + 1) % messages.size();
        }
    }

    private void announce(String message) {
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', prefix + message));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            start();
            sender.sendMessage(ChatColor.GREEN + "Loaded " + messages.size() + " messages.");
            return true;
        }
        announce(String.join(" ", args));
        return true;
    }
}
