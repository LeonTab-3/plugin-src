package com.leontab.chathistory;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.Deque;

public class ChatHistoryPlugin extends JavaPlugin implements Listener {

    private final Deque<String> last = new ArrayDeque<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        // Messages that not everybody could read stay private
        if (event.getRecipients().size() < Bukkit.getOnlinePlayers().size()) {
            return;
        }
        String text = event.getPlayer().getName() + ": " + ChatColor.stripColor(event.getMessage());
        // The chat runs beside the game
        getServer().getScheduler().runTask(this, () -> {
            last.addLast(text);
            while (last.size() > Math.max(1, Math.min(50, getConfig().getInt("messages", 10)))) {
                last.removeFirst();
            }
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        last.forEach(text -> event.getPlayer().sendMessage(ChatColor.GRAY + text));
    }
}
