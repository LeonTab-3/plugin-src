package com.leontab.redstonelimit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RedstoneLimitPlugin extends JavaPlugin implements Listener {

    private static final int WINDOW_TICKS = 200;

    private final Map<Location, Integer> changes = new HashMap<>();
    private final Set<Location> stopped = new HashSet<>();
    private int maxChanges;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxChanges = Math.max(20, getConfig().getInt("changes", 120));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            changes.clear();
            stopped.clear();
        }, WINDOW_TICKS, WINDOW_TICKS);
    }

    @EventHandler
    public void onChange(BlockRedstoneEvent event) {
        if (event.getOldCurrent() == event.getNewCurrent()) {
            return;
        }
        Location place = event.getBlock().getLocation();
        if (changes.merge(place, 1, Integer::sum) <= maxChanges) {
            return;
        }
        // Without power it stays quiet until the next ten seconds begin
        event.setNewCurrent(0);
        if (stopped.add(place) && stopped.size() == 1) {
            String text = "A fast redstone clock was stopped at " + place.getBlockX() + ", " + place.getBlockY() + ", "
                    + place.getBlockZ() + " in " + place.getWorld().getName() + ".";
            getLogger().info(text);
            if (getConfig().getBoolean("alerts", true)) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.hasPermission("redstonelimit.alerts")) {
                        player.sendMessage(ChatColor.YELLOW + text);
                    }
                }
            }
        }
    }
}
