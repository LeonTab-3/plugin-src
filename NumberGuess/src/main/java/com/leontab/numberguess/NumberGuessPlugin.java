package com.leontab.numberguess;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.ThreadLocalRandom;

public class NumberGuessPlugin extends JavaPlugin implements Listener {

    // The chat runs beside the server, 0 means that no round is running
    private volatile int number;
    private int max;
    private BukkitTask end;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        max = Math.max(10, getConfig().getInt("max", 500));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (number > 0) {
            sender.sendMessage(ChatColor.RED + "A round is already running.");
            return true;
        }
        start(ThreadLocalRandom.current().nextInt(max) + 1);
        return true;
    }

    void start(int secret) {
        number = secret;
        Bukkit.broadcastMessage(ChatColor.GOLD + "I think of a number from 1 to " + max
                + ". Write your guesses in the chat!");
        end = getServer().getScheduler().runTaskLater(this, () -> {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "Nobody found the number " + number + ".");
            number = 0;
        }, Math.max(10, getConfig().getLong("seconds", 120)) * 20);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String text = event.getMessage().trim();
        if (number == 0 || !text.matches("[0-9]{1,7}")) {
            return;
        }
        int guess = Integer.parseInt(text);
        Player player = event.getPlayer();
        getServer().getScheduler().runTask(this, () -> check(player, guess));
    }

    private void check(Player player, int guess) {
        if (number == 0) {
            return; // Someone was faster
        }
        if (guess != number) {
            Bukkit.broadcastMessage(ChatColor.AQUA + "" + guess + ": my number is "
                    + (number > guess ? "higher." : "lower."));
            return;
        }
        number = 0;
        end.cancel();
        Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " found it: " + guess + "!");
        String reward = getConfig().getString("reward", "");
        ItemStack item = reward.isBlank() ? null : Items.parse(this, reward);
        if (item != null) {
            Items.give(player, item);
        }
    }
}
