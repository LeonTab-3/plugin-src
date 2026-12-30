package com.leontab.nonogram;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class NonogramPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Picture().open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
