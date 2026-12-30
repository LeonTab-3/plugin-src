package com.leontab.foodplus;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.EnumMap;
import java.util.Map;

public class FoodPlusPlugin extends JavaPlugin implements Listener {

    private final Map<Material, PotionEffect> foods = new EnumMap<>(Material.class);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("foods");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Material food = Material.matchMaterial(name);
                PotionEffect effect = parse(section.getString(name, ""));
                if (food == null || effect == null) {
                    getLogger().warning("The food \"" + name + "\" in the config.yml is wrong.");
                } else {
                    foods.put(food, effect);
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    static PotionEffect parse(String text) {
        String[] parts = text.trim().split(" +");
        PotionEffectType type = PotionEffectType.getByName(parts[0]);
        if (type == null || parts.length != 3 || !parts[1].matches("[1-9][0-9]{0,4}") || !parts[2].matches("[1-9]")) {
            return null;
        }
        return new PotionEffect(type, Integer.parseInt(parts[1]) * 20, Integer.parseInt(parts[2]) - 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        PotionEffect effect = foods.get(event.getItem().getType());
        if (effect != null) {
            event.getPlayer().addPotionEffect(effect);
        }
    }
}
