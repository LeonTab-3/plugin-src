package com.leontab.chatbubbles;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChatBubblesPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, ArmorStand> bubbles = new HashMap<>();
    private final Map<UUID, Integer> numbers = new HashMap<>(); // Counts up, so an old timer keeps a new bubble

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::follow, 2, 2);
    }

    @Override
    public void onDisable() {
        bubbles.values().forEach(Entity::remove);
    }

    String shorten(String text) {
        String plain = ChatColor.stripColor(text);
        int limit = Math.max(5, getConfig().getInt("max-length", 60));
        return plain.length() <= limit ? plain : plain.substring(0, limit - 3) + "...";
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        // The chat runs beside the game, but entities may only be changed inside of it
        getServer().getScheduler().runTask(this, () -> show(event.getPlayer(), event.getMessage()));
    }

    void show(Player player, String text) {
        if (!player.isOnline() || player.isSneaking() || player.getGameMode() == GameMode.SPECTATOR
                || player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return;
        }
        remove(player);
        bubbles.put(player.getUniqueId(), player.getWorld().spawn(above(player), ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setPersistent(false);
            stand.setCustomName(shorten(text));
            stand.setCustomNameVisible(true);
        }));
        int number = numbers.merge(player.getUniqueId(), 1, Integer::sum);
        getServer().getScheduler().runTaskLater(this, () -> {
            if (numbers.getOrDefault(player.getUniqueId(), 0) == number) {
                remove(player);
            }
        }, Math.max(1, getConfig().getLong("seconds", 5)) * 20);
    }

    private static Location above(Player player) {
        return player.getLocation().add(0, 2.3, 0);
    }

    private void remove(Player player) {
        ArmorStand stand = bubbles.remove(player.getUniqueId());
        if (stand != null) {
            stand.remove();
        }
    }

    private void follow() {
        for (UUID id : List.copyOf(bubbles.keySet())) {
            Player player = Bukkit.getPlayer(id);
            if (player == null || player.isSneaking() || player.isDead()) {
                bubbles.remove(id).remove();
            } else {
                bubbles.get(id).teleport(above(player));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remove(event.getPlayer());
        numbers.remove(event.getPlayer().getUniqueId());
    }
}
