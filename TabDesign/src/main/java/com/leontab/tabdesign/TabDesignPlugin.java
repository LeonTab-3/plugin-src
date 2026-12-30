package com.leontab.tabdesign;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class TabDesignPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.setPlayerListHeaderFooter(textFor(player, "header"), textFor(player, "footer"));
            }
        }, 20, 40);
    }

    /** The day starts at 6 o'clock and has 24000 ticks. */
    static String clock(long time) {
        return String.format("%02d:%02d", (time / 1000 + 6) % 24, time % 1000 * 60 / 1000);
    }

    String textFor(Player player, String part) {
        return ChatColor.translateAlternateColorCodes('&', String.join("\n", getConfig().getStringList(part)))
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{max}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{ping}", String.valueOf(player.getPing()))
                .replace("{time}", clock(player.getWorld().getTime()))
                .replace("{name}", player.getName());
    }
}
