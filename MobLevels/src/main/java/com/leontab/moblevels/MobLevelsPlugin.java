package com.leontab.moblevels;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class MobLevelsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey levelKey;
    private double blocksPerLevel;
    private int maxLevel;
    private double healthPerLevel;
    private double damagePerLevel;
    private double experiencePerLevel;
    private boolean showName;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        levelKey = new NamespacedKey(this, "level");
        blocksPerLevel = Math.max(1, getConfig().getDouble("blocks-per-level", 250));
        maxLevel = Math.max(1, getConfig().getInt("max-level", 20));
        healthPerLevel = readPercent("health-per-level", 10);
        damagePerLevel = readPercent("damage-per-level", 5);
        experiencePerLevel = readPercent("experience-per-level", 20);
        showName = getConfig().getBoolean("show-name", true);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private double readPercent(String path, double standard) {
        return Math.max(0, getConfig().getDouble(path, standard)) / 100;
    }

    /** Level 1 is a normal monster. */
    int levelAt(Location location) {
        Location spawn = location.getWorld().getSpawnLocation();
        double distance = Math.hypot(location.getX() - spawn.getX(), location.getZ() - spawn.getZ());
        return (int) Math.min(maxLevel, 1 + Math.floor(distance / blocksPerLevel));
    }

    int levelOf(Entity entity) {
        return entity.getPersistentDataContainer().getOrDefault(levelKey, PersistentDataType.INTEGER, 1);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        // Other plugins make bosses with CUSTOM and give them their own health and name
        if (!(event.getEntity() instanceof Monster monster)
                || event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return;
        }
        int level = levelAt(event.getLocation());
        if (level == 1) {
            return;
        }
        monster.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);
        AttributeInstance health = monster.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(health.getBaseValue() * factor(level, healthPerLevel));
            monster.setHealth(health.getValue());
        }
        if (showName && monster.getCustomName() == null) {
            monster.setCustomName(ChatColor.RED + "Lv. " + level + " " + ChatColor.WHITE + nameOf(monster));
        }
    }

    private static String nameOf(Entity entity) {
        String name = entity.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static double factor(int level, double perLevel) {
        return 1 + (level - 1) * perLevel;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity attacker = event.getDamager();
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
            attacker = shooter;
        }
        int level = levelOf(attacker);
        if (level > 1) {
            event.setDamage(event.getDamage() * factor(level, damagePerLevel));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        int level = levelOf(event.getEntity());
        if (level > 1) {
            event.setDroppedExp((int) Math.round(event.getDroppedExp() * factor(level, experiencePerLevel)));
        }
    }
}
