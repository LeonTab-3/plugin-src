package com.leontab.pong;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class PongPlugin extends JavaPlugin {

    private final Invites invites = new Invites("pong", "Pong", (one, two) -> {
        Table table = new Table(this, one, two);
        table.open(one);
        table.open(two);
    });

    @Override
    public void onEnable() {
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return invites.run(sender, args);
    }
}
