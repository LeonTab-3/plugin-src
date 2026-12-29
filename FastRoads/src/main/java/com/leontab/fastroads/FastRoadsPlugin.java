package com.leontab.fastroads;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.EnumMap;
import java.util.Map;

public class FastRoadsPlugin extends JavaPlugin {

    private static final int CHECK_TICKS = 5;
    private static final int EFFECT_TICKS = 25; // A small gap in the road does not matter

    private final Map<Material, Integer> roads = new EnumMap<>(Material.class);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("roads");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Material material = Material.matchMaterial(name);
                int level = section.getInt(name);
                if (material == null || !material.isBlock() || level < 1 || level > 10) {
                    getLogger().warning("The road \"" + name + "\" in the config.yml is wrong.");
                } else {
                    roads.put(material, level);
                }
            }
        }
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check),
                CHECK_TICKS, CHECK_TICKS);
    }

    private void check(Player player) {
        // Paths are a bit lower than a full block, so the feet are inside of them
        Integer level = roads.get(player.getLocation().subtract(0, 0.2, 0).getBlock().getType());
        if (level != null && !player.isFlying() && !player.isDead()) {
            // The server keeps a stronger or longer potion
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, EFFECT_TICKS, level - 1, true, false,
                    false));
        }
    }
}
