package com.leontab.growingborder;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;

public class GrowingBorderPlugin extends JavaPlugin {

    private DataFile data; // "start": the first day

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "border.yml");
        if (getConfig().getBoolean("enabled")) {
            if (!data.yaml.contains("start")) {
                data.yaml.set("start", LocalDate.now().toEpochDay());
                data.save();
            }
            getServer().getScheduler().runTaskTimer(this, this::grow, 20, 12_000);
        }
    }

    double sizeAfter(long days) {
        double start = Math.max(1, getConfig().getDouble("start-size", 1000));
        double size = start + Math.max(0, days) * getConfig().getDouble("blocks-per-day", 100);
        return Math.min(Math.max(1, size), Math.max(start, getConfig().getDouble("max-size", 10_000)));
    }

    private long days() {
        return LocalDate.now().toEpochDay() - data.yaml.getLong("start");
    }

    private void grow() {
        World world = Bukkit.getWorld(getConfig().getString("world", "world"));
        if (world == null) {
            getLogger().warning("The world in the config.yml does not exist.");
            return;
        }
        double size = sizeAfter(days());
        if (world.getWorldBorder().getSize() != size) {
            // Slowly, so that everybody can watch it
            world.getWorldBorder().setSize(size, 60);
            Bukkit.broadcastMessage(ChatColor.AQUA + "The world is " + (int) size + " blocks wide now.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!getConfig().getBoolean("enabled")) {
            sender.sendMessage(ChatColor.YELLOW + "The growing border is turned off in the config.yml.");
        } else {
            sender.sendMessage(ChatColor.AQUA + "The world is " + (int) sizeAfter(days())
                    + " blocks wide. Tomorrow it is " + (int) sizeAfter(days() + 1) + ".");
        }
        return true;
    }
}
