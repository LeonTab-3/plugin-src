package com.leontab.revenge;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RevengePlugin extends JavaPlugin implements Listener {

    private record Target(UUID killer, long until) {
    }

    private final Map<UUID, Target> targets = new HashMap<>(); // By victim

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    void died(Player victim, Player killer) {
        Target own = targets.get(killer.getUniqueId());
        if (own != null && own.killer.equals(victim.getUniqueId()) && own.until > System.currentTimeMillis()) {
            targets.remove(killer.getUniqueId());
            Bukkit.broadcastMessage(ChatColor.DARK_RED + killer.getName() + " took revenge on " + victim.getName()
                    + "!");
        }
        targets.put(victim.getUniqueId(), new Target(killer.getUniqueId(),
                System.currentTimeMillis() + Math.max(1, getConfig().getLong("minutes", 10)) * 60_000));
        victim.sendMessage(ChatColor.RED + "Take revenge! You are stronger against " + killer.getName() + " now.");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null && !killer.equals(event.getEntity())) {
            died(event.getEntity(), killer);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        Target target = attacker instanceof Player player ? targets.get(player.getUniqueId()) : null;
        if (target != null && target.killer.equals(event.getEntity().getUniqueId())
                && target.until > System.currentTimeMillis()) {
            event.setDamage(event.getDamage() * (1 + Math.max(0, getConfig().getDouble("percent", 20)) / 100));
        }
    }
}
