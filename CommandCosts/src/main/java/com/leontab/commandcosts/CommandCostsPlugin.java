package com.leontab.commandcosts;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class CommandCostsPlugin extends JavaPlugin implements Listener {

    private record Asked(String message, long time) {
    }

    private final Map<UUID, Asked> asked = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    int priceOf(String input) {
        String name = input.substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
        PluginCommand command = Bukkit.getPluginCommand(name);
        String real = command == null ? name.substring(name.indexOf(':') + 1) : command.getName();
        return real.contains(".") ? 0 : Math.max(0, getConfig().getInt("commands." + real));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        int price = priceOf(event.getMessage());
        if (price == 0 || player.hasPermission("commandcosts.free")) {
            return;
        }
        Asked last = asked.remove(player.getUniqueId());
        if (last == null || !last.message.equals(event.getMessage())
                || System.currentTimeMillis() - last.time > 10_000) {
            event.setCancelled(true);
            asked.put(player.getUniqueId(), new Asked(event.getMessage(), System.currentTimeMillis()));
            player.sendMessage(ChatColor.YELLOW + "This costs " + price + " diamonds. Enter it again to pay.");
        } else if (!Diamonds.take(player, price)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        asked.remove(event.getPlayer().getUniqueId());
    }
}
