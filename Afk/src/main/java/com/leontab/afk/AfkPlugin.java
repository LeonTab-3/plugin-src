package com.leontab.afk;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class AfkPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Integer> idleSeconds = new HashMap<>();
    private final Set<UUID> away = new HashSet<>();
    private int autoSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        autoSeconds = Math.max(0, getConfig().getInt("auto-minutes", 5)) * 60;
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::countIdle, 20, 20);
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isAway(player)) {
                player.setPlayerListName(null);
            }
        }
        away.clear();
    }

    boolean isAway(Player player) {
        return away.contains(player.getUniqueId());
    }

    private void countIdle() {
        if (autoSeconds == 0) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            int idle = idleSeconds.merge(player.getUniqueId(), 1, Integer::sum);
            if (idle >= autoSeconds && !isAway(player)) {
                leave(player);
            }
        }
    }

    private void leave(Player player) {
        away.add(player.getUniqueId());
        player.setPlayerListName(ChatColor.GRAY + "[AFK] " + player.getName());
        Bukkit.broadcastMessage(ChatColor.GRAY + player.getName() + " is now away.");
    }

    private void showActivity(Player player) {
        idleSeconds.put(player.getUniqueId(), 0);
        if (away.remove(player.getUniqueId())) {
            player.setPlayerListName(null); // Back to the normal name
            Bukkit.broadcastMessage(ChatColor.GRAY + player.getName() + " is back.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can be away.");
            return true;
        }
        if (isAway(player)) {
            showActivity(player);
        } else {
            leave(player);
        }
        return true;
    }

    // Only turning the head counts. Water, minecarts and other players can move somebody who is away.
    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() != null && (event.getFrom().getYaw() != event.getTo().getYaw()
                || event.getFrom().getPitch() != event.getTo().getPitch())) {
            showActivity(event.getPlayer());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        showActivity(event.getPlayer());
    }

    // Chat runs outside the main thread, the lists here belong to the main thread
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        getServer().getScheduler().runTask(this, () -> showActivity(event.getPlayer()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        idleSeconds.put(event.getPlayer().getUniqueId(), 0);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        idleSeconds.remove(event.getPlayer().getUniqueId());
        away.remove(event.getPlayer().getUniqueId());
    }
}
