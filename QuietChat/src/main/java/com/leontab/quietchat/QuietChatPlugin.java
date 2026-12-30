package com.leontab.quietchat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class QuietChatPlugin extends JavaPlugin implements Listener {

    private final Set<UUID> quiet = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The console hears everything.");
        } else if (quiet.remove(player.getUniqueId())) {
            player.sendMessage(ChatColor.GREEN + "You see the chat again.");
        } else {
            quiet.add(player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + "The chat is quiet. Use /quietchat again or write something.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (quiet.remove(player.getUniqueId())) {
            player.sendMessage(ChatColor.GREEN + "You see the chat again.");
        }
        if (!player.hasPermission("quietchat.team")) {
            event.getRecipients().removeIf(listener -> quiet.contains(listener.getUniqueId()));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        quiet.remove(event.getPlayer().getUniqueId());
    }
}
