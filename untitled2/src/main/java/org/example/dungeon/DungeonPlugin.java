package org.example.dungeon;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.example.dungeon.commands.DungeonCommand;
import org.example.dungeon.listeners.DungeonCountdown;
import org.example.dungeon.listeners.PlayerDeathListener;

public class DungeonPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Load the configuration first, everything else reads from it
        saveDefaultConfig();

        getCommand("dungeon").setExecutor(new DungeonCommand(this, new DungeonCountdown(this)));

        // Without an economy, players would only see messages about money they never lost
        if (PlayerDeathListener.ECONOMY_CONNECTED) {
            Bukkit.getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        } else {
            getLogger().info("Money drops are off, because no economy plugin is connected yet.");
        }

        getLogger().info("Dungeon Plugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Dungeon Plugin disabled.");
    }
}
