package org.example;

import org.bukkit.plugin.java.JavaPlugin;

public class welcomepl extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("welcomePl has been enabled!");
        // Register the event listener
        getServer().getPluginManager().registerEvents(new WelcomeListener(), this);
    }
}
