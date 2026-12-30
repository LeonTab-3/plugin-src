package com.leontab.killassist;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class KillAssistPlugin extends JavaPlugin implements Listener {

    private record Hit(UUID attacker, double damage, long time) {
    }

    private final Map<UUID, List<Hit>> hits = new HashMap<>(); // By victim

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    void remember(UUID victim, UUID attacker, double damage, long now) {
        long limit = Math.max(1, getConfig().getLong("seconds", 20)) * 1000;
        List<Hit> list = hits.computeIfAbsent(victim, id -> new ArrayList<>());
        list.removeIf(hit -> now - hit.time > limit);
        list.add(new Hit(attacker, damage, now));
    }

    /** Returns everybody who did enough damage, without the killer. */
    Set<UUID> helpers(UUID victim, UUID killer, long now) {
        long limit = Math.max(1, getConfig().getLong("seconds", 20)) * 1000;
        Map<UUID, Double> sums = new HashMap<>();
        double total = 0;
        for (Hit hit : hits.getOrDefault(victim, List.of())) {
            if (now - hit.time <= limit) {
                sums.merge(hit.attacker, hit.damage, Double::sum);
                total += hit.damage;
            }
        }
        double needed = total * Math.max(1, Math.min(100, getConfig().getDouble("percent", 25))) / 100;
        return sums.entrySet().stream().filter(entry -> entry.getValue() >= needed && !entry.getKey().equals(killer))
                .map(Map.Entry::getKey).collect(Collectors.toSet());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (event.getEntity() instanceof Player victim && attacker instanceof Player player && !player.equals(victim)) {
            remember(victim.getUniqueId(), player.getUniqueId(), event.getFinalDamage(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        for (UUID id : helpers(victim.getUniqueId(), killer == null ? null : killer.getUniqueId(),
                System.currentTimeMillis())) {
            Player helper = Bukkit.getPlayer(id);
            if (helper != null) {
                helper.giveExp(Math.max(0, getConfig().getInt("experience", 10)));
                helper.sendMessage(ChatColor.GREEN + "You helped to kill " + victim.getName() + ".");
            }
        }
        hits.remove(victim.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        hits.remove(event.getPlayer().getUniqueId());
    }
}
