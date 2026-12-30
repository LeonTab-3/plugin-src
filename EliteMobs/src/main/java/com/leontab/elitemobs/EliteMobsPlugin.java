package com.leontab.elitemobs;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EliteMobsPlugin extends JavaPlugin implements Listener {

    /** What an elite monster does to the player it hits. */
    enum Power {
        FIERY(ChatColor.RED, "Fiery"),
        FROZEN(ChatColor.AQUA, "Frozen"),
        POISONOUS(ChatColor.DARK_GREEN, "Poisonous"),
        FAST(ChatColor.YELLOW, "Fast"),
        GIANT(ChatColor.DARK_PURPLE, "Mighty");

        private final ChatColor color;
        private final String text;

        Power(ChatColor color, String text) {
            this.color = color;
            this.text = text;
        }
    }

    private final List<ItemStack> loot = new ArrayList<>();
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "power");
        for (String text : getConfig().getStringList("loot")) {
            ItemStack item = Items.parse(this, text);
            if (item != null) {
                loot.add(item);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    Power powerOf(Entity entity) {
        String name = entity.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        return name == null ? null : Power.valueOf(name);
    }

    void makeElite(LivingEntity mob, Power power) {
        mob.getPersistentDataContainer().set(key, PersistentDataType.STRING, power.name());
        mob.setCustomName(power.color + power.text + " " + mob.getType().getKey().getKey().replace('_', ' '));
        mob.setCustomNameVisible(true);
        // Monsters with a name would never disappear otherwise
        mob.setRemoveWhenFarAway(true);
        AttributeInstance health = mob.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        health.setBaseValue(health.getBaseValue() * (power == Power.GIANT ? 4 : 2));
        mob.setHealth(health.getValue());
        if (power == Power.FAST) {
            mob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100_000_000, 1));
        }
        if (power == Power.FIERY) {
            mob.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 100_000_000, 0));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL && event.getEntity() instanceof Monster
                && event.getEntity().getCustomName() == null
                && random.nextDouble(100) < getConfig().getDouble("chance", 3)) {
            makeElite(event.getEntity(), Power.values()[random.nextInt(Power.values().length)]);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Entity attacker = event.getDamager() instanceof Projectile projectile
                && projectile.getShooter() instanceof Entity shooter ? shooter : event.getDamager();
        Power power = powerOf(attacker);
        if (power == null || !(event.getEntity() instanceof Player player)) {
            return;
        }
        switch (power) {
            case FIERY -> player.setFireTicks(80);
            case FROZEN -> player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 80, 1));
            case POISONOUS -> player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 80, 0));
            case GIANT -> event.setDamage(event.getDamage() * 1.5);
            default -> {
                // Being fast is enough
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(EntityDeathEvent event) {
        if (powerOf(event.getEntity()) != null && event.getEntity().getKiller() != null) {
            event.setDroppedExp(event.getDroppedExp() * 5);
            if (!loot.isEmpty()) {
                event.getDrops().add(loot.get(ThreadLocalRandom.current().nextInt(loot.size())).clone());
            }
        }
    }
}
