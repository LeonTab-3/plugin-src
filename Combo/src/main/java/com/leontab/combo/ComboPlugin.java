package com.leontab.combo;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ComboPlugin extends JavaPlugin implements Listener {

    private record Row(int hits, long time) {
    }

    private final Map<UUID, Row> rows = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    int count(UUID player, long now) {
        Row row = rows.get(player);
        long limit = (long) (Math.max(0.5, getConfig().getDouble("seconds", 3)) * 1000);
        int hits = row == null || now - row.time > limit ? 1 : row.hits + 1;
        rows.put(player, new Row(hits, now));
        return hits;
    }

    double factor(int hits) {
        double percent = Math.max(0, getConfig().getDouble("percent", 5)) * (hits - 1);
        return 1 + Math.min(Math.max(0, getConfig().getDouble("max-percent", 30)), percent) / 100;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        // Being hit ends the own row
        rows.remove(event.getEntity().getUniqueId());
        if (event.getDamager() instanceof Player player && event.getEntity() instanceof LivingEntity
                && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            int hits = count(player.getUniqueId(), System.currentTimeMillis());
            event.setDamage(event.getDamage() * factor(hits));
            if (hits > 1) {
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                        new TextComponent(ChatColor.GOLD + "" + hits + " hits in a row"));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        rows.remove(event.getPlayer().getUniqueId());
    }
}
