package com.leontab.pingkick;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PingKickPlugin extends JavaPlugin {

    private static final int CHECK_TICKS = 300;

    private final Map<UUID, Integer> slow = new HashMap<>();
    private int maxPing;
    private int maxChecks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxPing = Math.max(100, getConfig().getInt("max-ping", 500));
        maxChecks = Math.max(2, getConfig().getInt("checks", 4));
        getServer().getScheduler().runTaskTimer(this, this::check, CHECK_TICKS, CHECK_TICKS);
    }

    private void check() {
        slow.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);
        for (Player player : List.copyOf(Bukkit.getOnlinePlayers())) {
            if (player.getPing() <= maxPing || player.hasPermission("pingkick.bypass")) {
                slow.remove(player.getUniqueId());
                continue;
            }
            int count = slow.merge(player.getUniqueId(), 1, Integer::sum);
            if (count >= maxChecks) {
                slow.remove(player.getUniqueId());
                player.kickPlayer("Your connection is too slow (" + player.getPing() + " ms).");
            } else if (count == maxChecks - 1) {
                player.sendMessage(ChatColor.RED + "Your connection is very slow (" + player.getPing()
                        + " ms). You will be kicked if it stays like this.");
            }
        }
    }
}
