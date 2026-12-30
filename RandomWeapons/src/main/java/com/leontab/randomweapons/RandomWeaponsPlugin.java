package com.leontab.randomweapons;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class RandomWeaponsPlugin extends JavaPlugin {

    Game game;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        game = new Game(this);
    }

    @Override
    public void onDisable() {
        if (game != null) {
            game.end();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return game.run(sender, args);
    }
}
