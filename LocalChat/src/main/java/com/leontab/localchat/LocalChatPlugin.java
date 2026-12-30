package com.leontab.localchat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class LocalChatPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean canHear(Player listener, Player speaker) {
        double distance = Math.max(1, getConfig().getDouble("distance", 100));
        return listener.getWorld().equals(speaker.getWorld())
                && listener.getLocation().distanceSquared(speaker.getLocation()) <= distance * distance;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player speaker = event.getPlayer();
        event.getRecipients().removeIf(listener -> !canHear(listener, speaker));
        if (event.getRecipients().size() <= 1 && Bukkit.getOnlinePlayers().size() > 1) {
            speaker.sendMessage(ChatColor.GRAY + "Nobody is near enough to hear you. Use /shout to reach everybody.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }
        int hunger = Math.max(0, Math.min(20, getConfig().getInt("shout-hunger", 1)));
        if (sender instanceof Player player && player.getGameMode() == GameMode.SURVIVAL) {
            if (player.getFoodLevel() < hunger) {
                player.sendMessage(ChatColor.RED + "You are too hungry to shout.");
                return true;
            }
            player.setFoodLevel(player.getFoodLevel() - hunger);
        }
        Bukkit.broadcastMessage(ChatColor.GOLD + sender.getName() + " shouts: " + ChatColor.WHITE
                + ChatColor.stripColor(String.join(" ", args)));
        return true;
    }
}
