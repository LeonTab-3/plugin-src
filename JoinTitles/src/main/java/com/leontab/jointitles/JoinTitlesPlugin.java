package com.leontab.jointitles;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class JoinTitlesPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    String text(Player player, String path) {
        return ChatColor.translateAlternateColorCodes('&', getConfig().getString(path, ""))
                .replace("{player}", player.getName())
                .replace("{online}", "" + getServer().getOnlinePlayers().size())
                .replace("{max}", "" + getServer().getMaxPlayers());
    }

    private Sound sound() {
        String name = getConfig().getString("sound", "");
        try {
            return name.isBlank() ? null : Sound.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            getLogger().warning("There is no sound called " + name + ".");
            return null;
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String begin = player.hasPlayedBefore() ? "" : "new-";
        // While the world is loading, nobody would see it
        getServer().getScheduler().runTaskLater(this, () -> {
            if (!player.isOnline()) {
                return;
            }
            int ticks = Math.max(1, Math.min(30, getConfig().getInt("seconds", 4))) * 20;
            player.sendTitle(text(player, begin + "title"), text(player, begin + "subtitle"), 10, ticks, 20);
            Sound sound = sound();
            if (sound != null) {
                player.playSound(player.getLocation(), sound, 1, 1);
            }
        }, 30);
    }
}
