package org.example.clearchat;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ClearChatPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("ClearChatPlugin has been enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("ClearChatPlugin has been disabled");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("clearchat")) {
            // Only the players' chat is cleared, the console log stays readable
            for (Player player : Bukkit.getOnlinePlayers()) {
                for (int i = 0; i < 100; i++) {
                    player.sendMessage("");
                }
            }
            Bukkit.broadcastMessage("[ClearChat] The chat was cleared by " + sender.getName());
            return true;
        }
        return false;
    }
}
