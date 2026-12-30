package com.leontab.cookieclicker;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class CookieClickerPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        Menu.register(this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : getServer().getOnlinePlayers()) {
                if (player.getOpenInventory().getTopInventory() != null
                        && player.getOpenInventory().getTopInventory().getHolder() instanceof Bakery bakery) {
                    bakery.update(System.currentTimeMillis());
                }
            }
        }, 20, 20);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Bakery(this, player).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
