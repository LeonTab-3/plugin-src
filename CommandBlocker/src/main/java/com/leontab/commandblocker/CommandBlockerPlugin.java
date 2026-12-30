package com.leontab.commandblocker;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class CommandBlockerPlugin extends JavaPlugin implements Listener {

    private final Set<String> blocked = new HashSet<>();
    private String message;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().getStringList("commands").forEach(name -> blocked.add(name.toLowerCase(Locale.ROOT)));
        message = ChatColor.translateAlternateColorCodes('&', getConfig().getString("message", ""));
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isBlocked(String command) {
        String name = command.toLowerCase(Locale.ROOT);
        return blocked.contains(name.substring(name.indexOf(':') + 1));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (isBlocked(event.getMessage().substring(1).split(" ", 2)[0])
                && !player.hasPermission("commandblocker.bypass")) {
            event.setCancelled(true);
            if (!message.isEmpty()) {
                player.sendMessage(message);
            }
        }
    }

    /** Hides them from the list that appears after the /. */
    @EventHandler
    public void onSend(PlayerCommandSendEvent event) {
        if (!event.getPlayer().hasPermission("commandblocker.bypass")) {
            event.getCommands().removeIf(this::isBlocked);
        }
    }
}
