package com.leontab.flashbang;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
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
import org.bukkit.util.Vector;

import java.util.Map;

public class FlashBangPlugin extends JavaPlugin implements Listener {

    private SpecialItem bomb;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "bomb");
        bomb = new SpecialItem(this, "flashbang", Material.SNOWBALL, "Flash bang", "Look away!").craftedFrom(2, " D ",
                "DGD", " D ", Map.of('D', Material.GLOWSTONE_DUST, 'G', Material.GUNPOWDER));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bomb.give(sender, args);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Snowball ball && ball.getShooter() instanceof Player player
                && (bomb.is(ball.getItem()) || bomb.is(player.getInventory().getItemInMainHand()))) {
            ball.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        }
    }

    @EventHandler
    public void onLand(ProjectileHitEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            Location place = event.getEntity().getLocation();
            // Since 1.21.9 the flash needs a color
            Color color = Particle.FLASH.getDataType() == Color.class ? Color.WHITE : null;
            place.getWorld().spawnParticle(Particle.FLASH, place, 3, color);
            place.getWorld().playSound(place, Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 2, 1.5f);
            blind(place);
        }
    }

    static boolean looksAt(Location eyes, Location place) {
        Vector way = place.toVector().subtract(eyes.toVector());
        return way.lengthSquared() < 0.01 || eyes.getDirection().dot(way.normalize()) > 0.4;
    }

    void blind(Location place) {
        double radius = Math.max(1, Math.min(64, getConfig().getDouble("radius", 12)));
        int ticks = Math.max(1, Math.min(60, getConfig().getInt("seconds", 4))) * 20;
        for (Entity entity : place.getWorld().getNearbyEntities(place, radius, radius, radius)) {
            // Monsters cannot aim either
            if (entity instanceof LivingEntity living && looksAt(living.getEyeLocation(), place)) {
                living.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, ticks, 0));
                living.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, ticks, 1));
            }
        }
    }
}
