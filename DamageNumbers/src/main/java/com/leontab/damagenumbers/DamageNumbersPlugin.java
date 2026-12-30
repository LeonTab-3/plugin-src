package com.leontab.damagenumbers;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class DamageNumbersPlugin extends JavaPlugin implements Listener {

    private final Set<ArmorStand> numbers = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this,
                () -> numbers.forEach(stand -> stand.teleport(stand.getLocation().add(0, 0.08, 0))), 2, 2);
    }

    @Override
    public void onDisable() {
        numbers.forEach(Entity::remove);
    }

    /** Hearts are easier to read than half hearts. */
    static String format(double damage) {
        ChatColor color = damage >= 10 ? ChatColor.DARK_RED : damage >= 5 ? ChatColor.RED : ChatColor.YELLOW;
        return color + "-" + String.format(Locale.ROOT, "%.1f", damage / 2) + " ❤";
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (!(attacker instanceof Player) || !(event.getEntity() instanceof LivingEntity victim)
                || victim instanceof ArmorStand || event.getFinalDamage() <= 0) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Location place = victim.getLocation().add(random.nextDouble(-0.5, 0.5), 1, random.nextDouble(-0.5, 0.5));
        ArmorStand number = victim.getWorld().spawn(place, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setPersistent(false);
            stand.setCustomName(format(event.getFinalDamage()));
            stand.setCustomNameVisible(true);
        });
        numbers.add(number);
        getServer().getScheduler().runTaskLater(this, () -> {
            numbers.remove(number);
            number.remove();
        }, Math.max(1, Math.min(200, getConfig().getLong("duration", 20))));
    }
}
