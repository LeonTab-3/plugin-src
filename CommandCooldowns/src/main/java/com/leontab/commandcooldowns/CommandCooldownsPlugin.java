package com.leontab.commandcooldowns;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class CommandCooldownsPlugin extends JavaPlugin implements Listener {

    private final Map<String, Integer> seconds = new HashMap<>();
    private final Map<String, Long> lastUses = new HashMap<>(); // "<uuid> <command>"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("commands");
        if (section != null) {
            section.getKeys(false).forEach(name -> seconds.put(name.toLowerCase(Locale.ROOT),
                    Math.max(0, section.getInt(name))));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Other names of the same command, such as "essentials:home", must not be a way around. */
    static String realName(String input) {
        String name = input.substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
        PluginCommand command = Bukkit.getPluginCommand(name);
        return command == null ? name.substring(name.indexOf(':') + 1) : command.getName().toLowerCase(Locale.ROOT);
    }

    /** Returns the seconds to wait, or 0 if the command may run. Then it also counts as used. */
    long use(UUID player, String command, long now) {
        long wait = seconds.getOrDefault(command, 0) * 1000L;
        String key = player + " " + command;
        long left = lastUses.containsKey(key) ? lastUses.get(key) + wait - now : 0;
        if (left <= 0 && wait > 0) {
            lastUses.put(key, now);
        }
        return Math.max(0, (left + 999) / 1000);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("commandcooldowns.bypass")) {
            return;
        }
        long left = use(player.getUniqueId(), realName(event.getMessage()), System.currentTimeMillis());
        if (left > 0) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Wait " + left + " seconds before you use this again.");
        }
    }
}
