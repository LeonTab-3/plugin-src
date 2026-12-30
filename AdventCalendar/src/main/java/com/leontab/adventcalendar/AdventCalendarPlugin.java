package com.leontab.adventcalendar;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;

public class AdventCalendarPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Calendar(this, player, LocalDate.now()).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
