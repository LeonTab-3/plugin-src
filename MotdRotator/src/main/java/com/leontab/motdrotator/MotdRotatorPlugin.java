package com.leontab.motdrotator;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MotdRotatorPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    String format(String text, int online) {
        return ChatColor.translateAlternateColorCodes('&', text.replace("|", "\n")
                .replace("{online}", String.valueOf(online)));
    }

    @EventHandler
    public void onPing(ServerListPingEvent event) {
        List<String> texts = getConfig().getStringList("texts");
        if (!texts.isEmpty()) {
            event.setMotd(format(texts.get(ThreadLocalRandom.current().nextInt(texts.size())), event.getNumPlayers()));
        }
    }
}
