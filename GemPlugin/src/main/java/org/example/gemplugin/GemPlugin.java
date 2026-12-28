package org.example.gemplugin;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class GemPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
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
}
