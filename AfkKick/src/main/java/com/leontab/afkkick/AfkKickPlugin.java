package com.leontab.afkkick;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AfkKickPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Integer> idle = new ConcurrentHashMap<>(); // Seconds

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::check, 200, 200);
    }

    private void check() {
        int limit = Math.max(1, getConfig().getInt("minutes", 20)) * 60;
        boolean full = Bukkit.getOnlinePlayers().size() * 100
                >= Bukkit.getMaxPlayers() * getConfig().getInt("only-when-full", 0);
        for (Player player : List.copyOf(Bukkit.getOnlinePlayers())) {
            int seconds = idle.merge(player.getUniqueId(), 10, Integer::sum);
            if (player.hasPermission("afkkick.stay") || !full) {
                continue;
            }
            if (seconds >= limit) {
                player.kickPlayer("You did nothing for " + limit / 60 + " minutes.");
            } else if (limit - seconds <= 60 && limit - seconds > 50) {
                player.sendMessage(ChatColor.RED + "Are you still there? Move, or you will be kicked in a minute.");
            }
        }
    }

    private void active(Player player) {
        idle.put(player.getUniqueId(), 0);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        // Water and minecarts move players, but they cannot turn the head
        if (event.getTo() != null && (event.getFrom().getYaw() != event.getTo().getYaw()
                || event.getFrom().getPitch() != event.getTo().getPitch())) {
            active(event.getPlayer());
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        active(event.getPlayer());
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        active(event.getPlayer());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        active((Player) event.getWhoClicked());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        idle.remove(event.getPlayer().getUniqueId());
    }
}
