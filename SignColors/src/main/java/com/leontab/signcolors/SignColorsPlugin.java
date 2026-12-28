package com.leontab.signcolors;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.regex.Pattern;

public class SignColorsPlugin extends JavaPlugin implements Listener {

    // For example &#ffaa00
    private static final Pattern HEX_COLOR = Pattern.compile("&#([0-9a-fA-F]{6})");

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    static String color(String line) {
        // The server writes #ffaa00 as &x&f&f&a&a&0&0
        String codes = HEX_COLOR.matcher(line).replaceAll(match -> "&x" + match.group(1).replaceAll(".", "&$0"));
        return ChatColor.translateAlternateColorCodes('&', codes);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSign(SignChangeEvent event) {
        if (!event.getPlayer().hasPermission("signcolors.use")) {
            return;
        }
        for (int i = 0; i < event.getLines().length; i++) {
            String line = event.getLine(i);
            if (line != null && line.contains("&")) {
                event.setLine(i, color(line));
            }
        }
    }
}
