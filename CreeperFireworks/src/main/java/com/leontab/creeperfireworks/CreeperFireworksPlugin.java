package com.leontab.creeperfireworks;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class CreeperFireworksPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    static FireworkEffect createEffect() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        FireworkEffect.Type[] types = FireworkEffect.Type.values();
        return FireworkEffect.builder().with(types[random.nextInt(types.length)])
                .withColor(Color.fromRGB(random.nextInt(0x1000000)), Color.LIME)
                .withFade(Color.fromRGB(random.nextInt(0x1000000))).flicker(random.nextBoolean()).trail(true).build();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (!(event.getEntity() instanceof Creeper)) {
            return;
        }
        event.blockList().clear();
        Location place = event.getLocation().add(0, 1, 0);
        for (int i = 0; i < 3; i++) {
            Firework firework = (Firework) place.getWorld().spawnEntity(place, EntityType.FIREWORK);
            FireworkMeta meta = firework.getFireworkMeta();
            meta.addEffect(createEffect());
            firework.setFireworkMeta(meta);
            getServer().getScheduler().runTaskLater(this, firework::detonate, 1 + i * 4L);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Creeper
                && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                && !getConfig().getBoolean("hurts", true)) {
            event.setCancelled(true);
        }
    }
}
