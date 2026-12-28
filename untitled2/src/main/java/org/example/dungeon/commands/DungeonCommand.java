package org.example.dungeon.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.example.dungeon.DungeonPlugin;
import org.example.dungeon.listeners.DungeonCountdown;

import java.util.Locale;

public class DungeonCommand implements CommandExecutor {
    private final DungeonPlugin plugin;
    private final DungeonCountdown countdown;

    public DungeonCommand(DungeonPlugin plugin, DungeonCountdown countdown) {
        this.plugin = plugin;
        this.countdown = countdown;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);

        switch (action) {
            case "help":
                sender.sendMessage("/dungeon start - Start the countdown");
                sender.sendMessage("/dungeon forcestart - Skip the countdown");
                sender.sendMessage("/dungeon reload - Reload the configuration");
                return true;
            case "start":
                if (!plugin.getConfig().getBoolean("dungeon.enabled", true)) {
                    sender.sendMessage("The dungeon is disabled in the config.yml.");
                } else if (!countdown.start()) {
                    sender.sendMessage("The countdown is already running.");
                }
                return true;
            case "forcestart":
                if (!countdown.forceStart(sender.getName())) {
                    sender.sendMessage("No countdown is running. Use /dungeon start first.");
                }
                return true;
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage("Configuration reloaded.");
                return true;
            case "join":
            case "rewards":
                sender.sendMessage("This part of the dungeon is not finished yet.");
                return true;
            default:
                sender.sendMessage("Invalid command. Type /dungeon help for options.");
                return true;
        }
    }
}
