package org.example.gemplugin;

import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class GemPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        keepDamagedConfig();
        // Register event listeners
        GemListener gemListener = new GemListener(this);
        Bukkit.getPluginManager().registerEvents(gemListener, this);

        // Register the "/gems" and "/gem" commands
        this.getCommand("gems").setExecutor(new GemsCommand(gemListener));
        this.getCommand("gem").setExecutor(new GemCommand(gemListener));

        getLogger().info("GemPlugin has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("GemPlugin has been disabled.");
    }

    // The gems of all players are in the config.yml. If it is damaged, the next save would overwrite all of them.
    private void keepDamagedConfig() {
        File file = new File(getDataFolder(), "config.yml");
        if (!file.exists()) {
            return;
        }
        try {
            new YamlConfiguration().load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
            reloadConfig();
        }
    }
}
