package com.leontab.jockeys;

import org.bukkit.entity.Cow;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class JockeysPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isLucky(String path) {
        return ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble(path);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        // Only natural monsters, so farms and spawners stay as they are
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL) {
            return;
        }
        LivingEntity mob = event.getEntity();
        if (mob instanceof Spider && isLucky("spiders")) {
            ride(mob, Skeleton.class);
        } else if ((mob instanceof Cow || mob instanceof Pig || mob instanceof Sheep) && isLucky("animals")
                && mob.getWorld().getTime() > 13_000) {
            ride(mob, Zombie.class);
        } else if (mob instanceof Creeper && isLucky("creepers")) {
            Phantom phantom = mob.getWorld().spawn(mob.getLocation(), Phantom.class);
            // It would fly away with the creeper after the first sunrise
            phantom.setPersistent(false);
            phantom.addPassenger(mob);
        }
    }

    private static void ride(LivingEntity mob, Class<? extends Mob> rider) {
        Mob entity = mob.getWorld().spawn(mob.getLocation(), rider);
        if (entity instanceof Zombie zombie) {
            zombie.setBaby();
        }
        mob.addPassenger(entity);
    }
}
