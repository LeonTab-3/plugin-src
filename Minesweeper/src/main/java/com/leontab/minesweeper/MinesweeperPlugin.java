package com.leontab.minesweeper;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class MinesweeperPlugin extends JavaPlugin {

    private Record record;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        record = new Record(this, true);
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Field(Math.max(1, Math.min(40, getConfig().getInt("mines", 9))), record).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
