package com.leontab.scratchcards;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ScratchCardsPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can buy a card.");
        } else if (Diamonds.take(player, Math.max(1, getConfig().getInt("price", 2)))) {
            new Card(getConfig().getIntegerList("prizes"), Card.choose()).open(player);
        }
        return true;
    }
}
