package com.leontab.golddigger;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class GoldDiggerPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Mine().open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
