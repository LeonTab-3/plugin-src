package com.leontab.inventoryrestore;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

/** A YAML file in the folder of the plugin. A damaged file is kept under another name and never overwritten. */
class DataFile {

    final YamlConfiguration yaml = new YamlConfiguration();
    private final JavaPlugin plugin;
    private final File file;

    DataFile(JavaPlugin plugin, String name) {
        this.plugin = plugin;
        file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            return;
        }
        try {
            yaml.load(file);
        } catch (InvalidConfigurationException e) {
            File broken = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(broken)) {
                throw new IllegalStateException("Could not move the damaged file " + file, e);
            }
            plugin.getLogger().severe(name + " is damaged. It is now called " + broken.getName() + ".");
        } catch (IOException e) {
            // Starting without the data would overwrite it later
            throw new IllegalStateException("Could not read " + file, e);
        }
    }

    void save() {
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save " + file.getName() + ": " + e.getMessage());
        }
    }
}
