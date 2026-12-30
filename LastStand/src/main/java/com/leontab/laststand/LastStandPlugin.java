package com.leontab.laststand;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class LastStandPlugin extends JavaPlugin implements Listener {

    private final Set<UUID> angry = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    double factor(double health) {
        double below = Math.max(1.1, getConfig().getDouble("below", 8));
        double most = Math.max(0, Math.min(500, getConfig().getDouble("max-percent", 40))) / 100;
        return health >= below ? 1 : 1 + most * Math.min(1, (below - health) / (below - 1));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object source = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (source instanceof Player player) {
            event.setDamage(event.getDamage() * factor(player.getHealth()));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHurt(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            getServer().getScheduler().runTask(this, () -> check(player));
        }
    }

    private void check(Player player) {
        boolean isAngry = !player.isDead() && factor(player.getHealth()) > 1;
        if (!isAngry) {
            angry.remove(player.getUniqueId());
        } else if (angry.add(player.getUniqueId())) {
            player.sendMessage(ChatColor.DARK_RED + "Last stand! You hit harder now.");
            player.playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 0.6f, 1.2f);
        }
    }

    @EventHandler
    public void onHeal(EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof Player player && angry.contains(player.getUniqueId())) {
            getServer().getScheduler().runTask(this, () -> check(player));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        angry.remove(event.getPlayer().getUniqueId());
    }
}
