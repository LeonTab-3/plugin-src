package org.example.chatcooldown;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatCooldownPlugin extends JavaPlugin implements Listener {

    // Time when players last chatted. Concurrent, because the chat event runs outside the main thread.
    private final Map<UUID, Long> lastChatTime = new ConcurrentHashMap<>();

    // Cooldown time in milliseconds
    private long cooldownMillis;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldownMillis = Math.max(0, getConfig().getLong("cooldown-seconds", 5)) * 1000;

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ChatCooldown plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ChatCooldown plugin has been disabled.");
    }

    // Messages that another plugin already blocked do not start the cooldown
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();

        Long lastTime = lastChatTime.get(playerId);
        if (lastTime != null && currentTime - lastTime < cooldownMillis) {
            // Round up, so the player never sees "0 more seconds"
            long timeLeft = (cooldownMillis - (currentTime - lastTime) + 999) / 1000;
            player.sendMessage(ChatColor.RED + "You must wait " + timeLeft + " more seconds before chatting again.");
            event.setCancelled(true);
            return;
        }

        lastChatTime.put(playerId, currentTime);
    }

    // Forget expired entries, but keep running cooldowns so that relogging does not skip them
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        long currentTime = System.currentTimeMillis();
        lastChatTime.values().removeIf(lastTime -> currentTime - lastTime >= cooldownMillis);
    }
}
