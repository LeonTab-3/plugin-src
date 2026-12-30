package com.leontab.keeplevels;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class KeepLevelsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "insured");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isInsured(Player player) {
        return player.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have experience.");
        } else if (isInsured(player)) {
            player.sendMessage(ChatColor.YELLOW + "Your next death is already insured.");
        } else if (Diamonds.take(player, Math.max(1, getConfig().getInt("price", 3)))) {
            player.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            player.sendMessage(ChatColor.GREEN + "You keep your experience when you die the next time.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (isInsured(player) && !event.getKeepLevel()) {
            player.getPersistentDataContainer().remove(key);
            event.setKeepLevel(true);
            event.setDroppedExp(0);
            player.sendMessage(ChatColor.GREEN + "The insurance saved your experience. Buy a new one with /insurance.");
        }
    }
}
