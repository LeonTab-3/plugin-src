package com.leontab.entitylimit;

import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class EntityLimitPlugin extends JavaPlugin implements Listener {

    private final Map<EntityType, Integer> limits = new EnumMap<>(EntityType.class);
    private int limit;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        limit = Math.max(1, getConfig().getInt("limit", 40));
        ConfigurationSection section = getConfig().getConfigurationSection("limits");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                try {
                    limits.put(EntityType.valueOf(name.toUpperCase(Locale.ROOT)), Math.max(0, section.getInt(name)));
                } catch (IllegalArgumentException e) {
                    getLogger().warning("The kind \"" + name + "\" in the config.yml does not exist.");
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isFull(Entity newcomer) {
        EntityType type = newcomer.getType();
        int count = 0;
        for (Entity entity : newcomer.getLocation().getChunk().getEntities()) {
            if (entity.getType() == type && !entity.equals(newcomer)) {
                count++;
            }
        }
        return count >= limits.getOrDefault(type, limit);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        // Other plugins know what they do
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM && isFull(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    /** Tells the player before they feed the animals for nothing. */
    @EventHandler(ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        if (isFull(event.getEntity())) {
            event.setCancelled(true);
            if (event.getBreeder() instanceof Player player) {
                player.sendMessage(ChatColor.RED + "There are too many animals of this kind here.");
            }
        }
    }
}
