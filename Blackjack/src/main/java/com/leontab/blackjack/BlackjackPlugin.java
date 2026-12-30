package com.leontab.blackjack;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** Only for fun: nobody can win or lose items. The record is the most wins in a row. */
public class BlackjackPlugin extends JavaPlugin {

    private Record record;

    @Override
    public void onEnable() {
        record = new Record(this, false);
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Table(record).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
