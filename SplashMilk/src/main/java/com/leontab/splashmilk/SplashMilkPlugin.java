package com.leontab.splashmilk;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;

public class SplashMilkPlugin extends JavaPlugin implements Listener {

    private SpecialItem milk;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "milk");
        milk = new SpecialItem(this, "splashmilk", Material.SPLASH_POTION, "Splash milk", "Removes all effects")
                .craftedFrom(2, " G ", " M ", " B ", Map.of('G', Material.GUNPOWDER, 'M', Material.MILK_BUCKET, 'B',
                        Material.GLASS_BOTTLE));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return milk.give(sender, args);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLand(ProjectileHitEvent event) {
        if (event.getEntity() instanceof ThrownPotion bottle && milk.is(bottle.getItem())) {
            clean(bottle.getLocation());
        }
    }

    int clean(Location place) {
        double radius = Math.max(1, Math.min(30, getConfig().getDouble("radius", 4)));
        int count = 0;
        for (Entity entity : place.getWorld().getNearbyEntities(place, radius, radius, radius)) {
            if (entity instanceof LivingEntity living) {
                List.copyOf(living.getActivePotionEffects()).forEach(
                        effect -> living.removePotionEffect(effect.getType()));
                count++;
            }
        }
        return count;
    }
}
