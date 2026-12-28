package org.example.battlepass;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class SpiderAbilityPlugin extends JavaPlugin {
    private SpiderKillListener listener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        listener = new SpiderKillListener(this);
        Bukkit.getPluginManager().registerEvents(listener, this);
        // Twice per second is enough to notice picked up or dropped string
        Bukkit.getScheduler().runTaskTimer(this, listener::updateFlight, 10L, 10L);
        getLogger().info("SpiderAbility Plugin Enabled");
    }

    @Override
    public void onDisable() {
        if (listener != null) {
            listener.revokeAllFlight();
        }
        getLogger().info("SpiderAbility Plugin Disabled");
    }
}
