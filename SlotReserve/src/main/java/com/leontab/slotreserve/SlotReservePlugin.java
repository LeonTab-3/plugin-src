package com.leontab.slotreserve;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SlotReservePlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLogin(PlayerLoginEvent event) {
        boolean isFull = event.getResult() == PlayerLoginEvent.Result.KICK_FULL;
        if (!isFull && event.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            return; // Banned players stay outside
        }
        if (event.getPlayer().isOp() || event.getPlayer().hasPermission("slotreserve.join")) {
            event.allow();
        } else if (isFull || !hasRoom(getServer().getOnlinePlayers().size(), getServer().getMaxPlayers())) {
            event.disallow(PlayerLoginEvent.Result.KICK_FULL, ChatColor.translateAlternateColorCodes('&',
                    getConfig().getString("message", "The server is full.")));
        }
    }

    boolean hasRoom(int online, int most) {
        return online < most - Math.max(0, Math.min(most, getConfig().getInt("reserved", 2)));
    }
}
