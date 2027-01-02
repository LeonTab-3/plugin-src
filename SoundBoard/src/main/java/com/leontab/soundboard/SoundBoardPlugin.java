package com.leontab.soundboard;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class SoundBoardPlugin extends JavaPlugin {

    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("cooldown", 1));
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Board(Math.max(1, Math.min(200, getConfig().getInt("radius", 32))), cooldown).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
