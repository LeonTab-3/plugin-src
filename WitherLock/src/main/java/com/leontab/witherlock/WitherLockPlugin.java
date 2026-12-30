package com.leontab.witherlock;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wither;
import org.bukkit.entity.WitherSkull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class WitherLockPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean isAllowed(Location place) {
        return getConfig().getStringList("worlds").contains(place.getWorld().getName())
                || place.getY() < getConfig().getDouble("below-height", 0);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBuild(CreatureSpawnEvent event) {
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.BUILD_WITHER || isAllowed(event.getLocation())) {
            return;
        }
        event.setCancelled(true);
        String text = getConfig().getString("message", "");
        for (Player player : event.getLocation().getWorld().getPlayers()) {
            if (!text.isBlank() && player.getLocation().distanceSquared(event.getLocation()) < 100) {
                player.sendMessage(ChatColor.RED + text);
            }
        }
    }

    /** A wither from the Nether may fly around, but outside of its places it breaks nothing. */
    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if ((event.getEntity() instanceof Wither || event.getEntity() instanceof WitherSkull)
                && !isAllowed(event.getLocation())) {
            event.blockList().clear();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEat(EntityChangeBlockEvent event) {
        if (event.getEntity() instanceof Wither && !isAllowed(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }
}
