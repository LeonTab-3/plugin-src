package com.leontab.rottenleather;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class RottenLeatherPlugin extends JavaPlugin {

    private final List<NamespacedKey> keys = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        int ticks = Math.max(1, Math.min(3600, getConfig().getInt("seconds", 10))) * 20;
        for (String line : getConfig().getStringList("recipes")) {
            Material[] recipe = parse(line);
            if (recipe == null) {
                getLogger().warning("The recipe \"" + line + "\" in the config.yml is wrong.");
                continue;
            }
            NamespacedKey key = new NamespacedKey(this, recipe[0].getKey().getKey());
            Bukkit.removeRecipe(key);
            Bukkit.addRecipe(new FurnaceRecipe(key, new ItemStack(recipe[1]), recipe[0], 0.1f, ticks));
            keys.add(key);
        }
        getLogger().info(keys.size() + " recipes were added.");
    }

    @Override
    public void onDisable() {
        keys.forEach(Bukkit::removeRecipe);
    }

    /** Returns the input and the result, or null. */
    static Material[] parse(String line) {
        String[] parts = line.split("=");
        Material input = Material.matchMaterial(parts[0].trim());
        Material result = parts.length == 2 ? Material.matchMaterial(parts[1].trim()) : null;
        return input == null || result == null || !input.isItem() || !result.isItem() || input.isAir()
                || result.isAir() ? null : new Material[]{input, result};
    }
}
