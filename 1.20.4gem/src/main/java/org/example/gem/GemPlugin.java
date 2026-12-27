package org.example.gem;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class GemPlugin extends JavaPlugin {

    private GemAbilities abilities;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // Register event listeners
        GemListener gemListener = new GemListener(this);
        abilities = new GemAbilities(this);
        Bukkit.getPluginManager().registerEvents(gemListener, this);
        Bukkit.getPluginManager().registerEvents(abilities, this);

        // Register the "/gems", "/gem" and "/usegem" commands
        this.getCommand("gems").setExecutor(new GemsCommand(gemListener));
        this.getCommand("gem").setExecutor(new GemCommand(gemListener));
        this.getCommand("usegem").setExecutor(new UseGemCommand(this, gemListener, abilities));

        getLogger().info("GemPlugin has been enabled.");
    }

    @Override
    public void onDisable() {
        if (abilities != null) {
            abilities.shutdown();
        }
        getLogger().info("GemPlugin has been disabled.");
    }
}
