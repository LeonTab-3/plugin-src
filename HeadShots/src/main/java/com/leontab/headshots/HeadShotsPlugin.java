package com.leontab.headshots;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class HeadShotsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** The head is the part above the eyes and a bit below them. */
    static boolean isHead(double arrowY, double feetY, double eyeHeight) {
        return arrowY >= feetY + eyeHeight - 0.25;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Projectile arrow) || !(arrow.getShooter() instanceof Player shooter)
                || !(event.getEntity() instanceof LivingEntity victim) || event.getDamage() <= 0
                || !(victim instanceof Player) && !getConfig().getBoolean("monsters", true)) {
            return;
        }
        if (isHead(arrow.getLocation().getY(), victim.getLocation().getY(), victim.getEyeHeight())) {
            event.setDamage(event.getDamage() * Math.max(1, getConfig().getDouble("multiplier", 1.5)));
            shooter.sendMessage(ChatColor.GOLD + "Headshot!");
            shooter.playSound(shooter.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1, 0.5f);
        }
    }
}
