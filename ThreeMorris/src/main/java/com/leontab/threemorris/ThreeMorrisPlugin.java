package com.leontab.threemorris;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class ThreeMorrisPlugin extends JavaPlugin {

    private final Invites invites = new Invites("threemorris", "three men's morris", (one, two) -> {
        Board board = new Board(one, two);
        board.open(one);
        board.open(two);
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
