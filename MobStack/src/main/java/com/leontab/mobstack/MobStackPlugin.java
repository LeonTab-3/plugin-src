package com.leontab.mobstack;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class MobStackPlugin extends JavaPlugin implements Listener {

    private final Set<UUID> keeps = new HashSet<>(); // Monsters with items that they found
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "count");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getWorlds().forEach(this::merge), 100, 100);
    }

    int count(Entity entity) {
        return entity.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 1);
    }

    private void setCount(LivingEntity entity, int count) {
        entity.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, count);
        entity.setCustomName(count < 2 ? null : ChatColor.YELLOW + "" + count + "x "
                + entity.getType().name().toLowerCase(Locale.ROOT).replace('_', ' '));
    }

    private boolean isFree(Entity entity) {
        // The number is no name of its own
        return entity instanceof LivingEntity && !entity.isDead() && entity.getPassengers().isEmpty()
                && !entity.isInsideVehicle() && (entity.getCustomName() == null || count(entity) > 1)
                && !keeps.contains(entity.getUniqueId())
                && getConfig().getStringList("types").contains(entity.getType().name());
    }

    /** Somebody would miss what a monster picked up if it disappeared in a stack. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            keeps.add(event.getEntity().getUniqueId());
        }
    }

    private static boolean isSame(Entity one, Entity two) {
        return one.getType() == two.getType()
                && (!(one instanceof Slime slime) || slime.getSize() == ((Slime) two).getSize())
                && (!(one instanceof Zombie zombie) || zombie.isAdult() == ((Zombie) two).isAdult());
    }

    void merge(World world) {
        double radius = Math.max(1, Math.min(32, getConfig().getDouble("radius", 6)));
        int most = Math.max(2, getConfig().getInt("most", 50));
        for (LivingEntity entity : world.getLivingEntities()) {
            if (!isFree(entity)) {
                continue;
            }
            for (Entity other : entity.getNearbyEntities(radius, radius, radius)) {
                if (isFree(other) && isSame(entity, other) && count(entity) + count(other) <= most) {
                    setCount(entity, count(entity) + count(other));
                    other.remove();
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        keeps.remove(dead.getUniqueId());
        int left = count(dead) - 1;
        if (left < 1) {
            return;
        }
        LivingEntity next = (LivingEntity) dead.getWorld().spawnEntity(dead.getLocation(), dead.getType());
        setCount(next, left);
        // The small slimes that come out of it take over the name
        dead.setCustomName(null);
        if (next instanceof Slime slime) {
            slime.setSize(((Slime) dead).getSize());
        }
        if (next instanceof Zombie zombie && !((Zombie) dead).isAdult()) {
            zombie.setBaby();
        }
        if (next instanceof Mob mob && dead.getKiller() != null) {
            mob.setTarget(dead.getKiller());
        }
    }
}
