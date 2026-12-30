package com.leontab.reactiontest;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ReactionTestPlugin extends JavaPlugin {

    private Record record;

    @Override
    public void onEnable() {
        record = new Record(this, true);
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Lights(this, player, record).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
