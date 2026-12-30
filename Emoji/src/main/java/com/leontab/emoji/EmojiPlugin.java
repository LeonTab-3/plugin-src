package com.leontab.emoji;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class EmojiPlugin extends JavaPlugin implements Listener {

    private final Map<String, String> symbols = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("symbols");
        if (section != null) {
            section.getKeys(false).forEach(name -> symbols.put(":" + name.toLowerCase(Locale.ROOT) + ":",
                    section.getString(name, "")));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    String replace(String text) {
        String result = text;
        for (Map.Entry<String, String> symbol : symbols.entrySet()) {
            result = result.replace(symbol.getKey(), symbol.getValue());
        }
        return result;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        event.setMessage(replace(event.getMessage()));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onSign(SignChangeEvent event) {
        for (int line = 0; line < event.getLines().length; line++) {
            if (event.getLine(line) != null) {
                event.setLine(line, replace(event.getLine(line)));
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Write these words in the chat or on a sign:");
        sender.sendMessage(symbols.entrySet().stream().map(symbol -> ChatColor.WHITE + symbol.getValue()
                + ChatColor.GRAY + " " + symbol.getKey()).collect(Collectors.joining("  ")));
        return true;
    }
}
