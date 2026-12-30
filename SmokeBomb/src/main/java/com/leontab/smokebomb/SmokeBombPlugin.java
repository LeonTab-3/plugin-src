package com.leontab.smokebomb;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;

public class SmokeBombPlugin extends JavaPlugin implements Listener {

    private SpecialItem bomb;
    private NamespacedKey key;
    private double radius;
    private int ticks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, Math.min(15, getConfig().getDouble("radius", 4)));
        ticks = Math.max(1, Math.min(60, getConfig().getInt("seconds", 5))) * 20;
        key = new NamespacedKey(this, "bomb");
        bomb = new SpecialItem(this, "smokebomb", Material.SNOWBALL, "Smoke bomb", "Throw it and disappear")
                .craftedFrom(2, " D ", "PGP", " P ", Map.of('D', Material.GRAY_DYE, 'P', Material.PAPER, 'G',
                        Material.GUNPOWDER));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bomb.give(sender, args);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (event.getEntity().getShooter() instanceof Player player && event.getEntity() instanceof Snowball
                && (bomb.is(player.getInventory().getItemInMainHand())
                || bomb.is(player.getInventory().getItemInOffHand())
                && player.getInventory().getItemInMainHand().getType() != Material.SNOWBALL)) {
            event.getEntity().getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        }
    }

    @EventHandler
    public void onLand(ProjectileHitEvent event) {
        Projectile ball = event.getEntity();
        if (ball.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            Entity thrower = ball.getShooter() instanceof Entity entity ? entity : null;
            affect(ball.getLocation(), thrower);
            for (int i = 0; i <= ticks / 10; i++) {
                getServer().getScheduler().runTaskLater(this, () -> ball.getWorld().spawnParticle(
                        Particle.CAMPFIRE_COSY_SMOKE, ball.getLocation(), 60, radius / 2, 1, radius / 2, 0.01),
                        i * 10L);
            }
        }
    }

    /** The thrower becomes invisible, all others in the cloud blind. */
    void affect(Location place, Entity thrower) {
        for (Entity entity : place.getWorld().getNearbyEntities(place, radius, radius, radius)) {
            if (entity.equals(thrower)) {
                ((LivingEntity) entity).addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, ticks, 0));
            } else if (entity instanceof LivingEntity enemy) {
                enemy.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, ticks, 0));
            }
        }
    }
}
