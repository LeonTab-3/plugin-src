package com.leontab.oregenerator;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class OreGeneratorPlugin extends JavaPlugin implements Listener {

    private final Map<Material, Integer> blocks = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("blocks");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Material material = Material.matchMaterial(name);
                if (material == null || !material.isBlock() || section.getInt(name) < 0) {
                    getLogger().warning("The block \"" + name + "\" in the config.yml is wrong.");
                } else {
                    blocks.put(material, section.getInt(name));
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    Material choose() {
        int sum = blocks.values().stream().mapToInt(weight -> weight).sum();
        if (sum <= 0) {
            return Material.COBBLESTONE;
        }
        int number = ThreadLocalRandom.current().nextInt(sum);
        for (Map.Entry<Material, Integer> entry : blocks.entrySet()) {
            number -= entry.getValue();
            if (number < 0) {
                return entry.getKey();
            }
        }
        return Material.COBBLESTONE;
    }

    @EventHandler(ignoreCancelled = true)
    public void onForm(BlockFormEvent event) {
        if (event.getNewState().getType() == Material.COBBLESTONE) {
            event.getNewState().setType(choose());
        }
    }
}
