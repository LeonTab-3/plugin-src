package com.leontab.poisondagger;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Map;

public class PoisonDaggerPlugin extends JavaPlugin implements Listener {

    private SpecialItem dagger;

    @Override
    public void onEnable() {
        dagger = new SpecialItem(this, "poisondagger", Material.IRON_SWORD, "Poison dagger", "Poisons who you hit",
                "Twice as strong from behind").craftedFrom(1, " E ", " I ", " S ", Map.of('E', Material.SPIDER_EYE, 'I',
                Material.IRON_INGOT, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return dagger.give(sender, args);
    }

    static boolean isBehind(Location attacker, Location victim) {
        Vector looks = victim.getDirection().setY(0);
        Vector way = victim.toVector().subtract(attacker.toVector()).setY(0);
        return looks.lengthSquared() > 0 && way.lengthSquared() > 0
                && looks.normalize().dot(way.normalize()) > 0.5;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player && event.getEntity() instanceof LivingEntity enemy
                && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && dagger.is(player.getInventory().getItemInMainHand())) {
            enemy.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 80, 0));
            if (isBehind(player.getLocation(), enemy.getLocation())) {
                event.setDamage(event.getDamage() * 2);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1, 1);
            }
        }
    }
}
