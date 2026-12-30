package com.leontab.battleship;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class BattleshipPlugin extends JavaPlugin {

    private final Invites invites = new Invites("battleship", "battleship", (one, two) -> new Battle(one, two).begin());

    @Override
    public void onEnable() {
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return invites.run(sender, args);
    }
}
