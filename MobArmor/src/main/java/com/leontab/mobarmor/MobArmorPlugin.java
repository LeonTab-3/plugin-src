package com.leontab.mobarmor;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class MobArmorPlugin extends JavaPlugin implements Listener {

    private static final List<String> PIECES = List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS");

    private final Map<String, Integer> materials = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("materials");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                String material = name.toUpperCase(Locale.ROOT);
                if (Material.getMaterial(material + "_HELMET") == null || section.getInt(name) <= 0) {
                    getLogger().warning("The material \"" + name + "\" in the config.yml is wrong.");
                } else {
                    materials.put(material, section.getInt(name));
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    String chooseMaterial() {
        int number = ThreadLocalRandom.current().nextInt(materials.values().stream().mapToInt(i -> i).sum());
        for (Map.Entry<String, Integer> entry : materials.entrySet()) {
            number -= entry.getValue();
            if (number < 0) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException();
    }

    void dress(EntityEquipment equipment) {
        String material = chooseMaterial();
        float dropChance = (float) Math.max(0, Math.min(100, getConfig().getDouble("drop-chance", 5))) / 100;
        for (String piece : PIECES) {
            if (ThreadLocalRandom.current().nextInt(3) == 0) {
                continue; // Not everybody has everything
            }
            ItemStack item = new ItemStack(Material.valueOf(material + "_" + piece));
            switch (piece) {
                case "HELMET" -> equipment.setHelmet(item);
                case "CHESTPLATE" -> equipment.setChestplate(item);
                case "LEGGINGS" -> equipment.setLeggings(item);
                default -> equipment.setBoots(item);
            }
        }
        equipment.setHelmetDropChance(dropChance);
        equipment.setChestplateDropChance(dropChance);
        equipment.setLeggingsDropChance(dropChance);
        equipment.setBootsDropChance(dropChance);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        LivingEntity mob = event.getEntity();
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL && !materials.isEmpty()
                && (mob instanceof Zombie || mob instanceof AbstractSkeleton) && mob.getEquipment() != null
                && ThreadLocalRandom.current().nextInt(100) < getConfig().getInt("chance", 25)) {
            dress(mob.getEquipment());
        }
    }
}
