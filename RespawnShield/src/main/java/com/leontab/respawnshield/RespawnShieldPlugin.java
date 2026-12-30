package com.leontab.respawnshield;

import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RespawnShieldPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, BukkitTask> shields = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        protect(event.getPlayer());
    }

    void protect(Player player) {
        int seconds = Math.max(1, Math.min(120, getConfig().getInt("seconds", 6)));
        end(player, null);
        player.sendMessage(ChatColor.AQUA + "You are safe for " + seconds + " seconds.");
        shields.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this,
                () -> end(player, "Your shield is gone."), seconds * 20L));
    }

    private void end(Player player, String text) {
        BukkitTask task = shields.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            if (text != null) {
                player.sendMessage(ChatColor.YELLOW + text);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        // Falling into the void still kills, or somebody would fall forever
        if (event.getEntity() instanceof Player player && shields.containsKey(player.getUniqueId())
                && event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        Object source = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (source instanceof Player player && event.getEntity() instanceof LivingEntity) {
            end(player, "You attacked somebody. Your shield is gone.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        end(event.getPlayer(), null);
    }
}
