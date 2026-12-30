package com.leontab.scarecrow;

import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ScarecrowPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean isScarecrow(Entity entity) {
        if (!(entity instanceof ArmorStand stand) || stand.getEquipment() == null
                || stand.getEquipment().getHelmet() == null) {
            return false;
        }
        Material head = stand.getEquipment().getHelmet().getType();
        return head == Material.CARVED_PUMPKIN || head == Material.JACK_O_LANTERN;
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (!(event.getEntity() instanceof Enemy) || reason != CreatureSpawnEvent.SpawnReason.NATURAL
                && reason != CreatureSpawnEvent.SpawnReason.REINFORCEMENTS
                && reason != CreatureSpawnEvent.SpawnReason.PATROL) {
            return;
        }
        double radius = Math.max(1, Math.min(64, getConfig().getDouble("radius", 24)));
        if (event.getLocation().getWorld().getNearbyEntities(event.getLocation(), radius, radius, radius).stream()
                .anyMatch(ScarecrowPlugin::isScarecrow)) {
            event.setCancelled(true);
        }
    }
}
