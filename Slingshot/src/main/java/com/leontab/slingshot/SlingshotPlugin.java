package com.leontab.slingshot;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SlingshotPlugin extends JavaPlugin implements Listener {

    private static final long FULL_MILLIS = 3000;

    private final Map<UUID, Long> loading = new HashMap<>(); // Since when
    private final Map<UUID, Long> flying = new HashMap<>(); // The next fall is free until this time

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static boolean isSlingshot(Player player) {
        Block slime = player.getLocation().subtract(0, 0.5, 0).getBlock();
        Material below = slime.getRelative(BlockFace.DOWN).getType();
        return slime.getType() == Material.SLIME_BLOCK
                && (below == Material.PISTON || below == Material.STICKY_PISTON);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        if (event.isSneaking()) {
            if (isSlingshot(player)) {
                loading.put(player.getUniqueId(), now);
                player.playSound(player.getLocation(), Sound.ITEM_CROSSBOW_LOADING_MIDDLE, 1, 0.7f);
            }
            return;
        }
        Long since = loading.remove(player.getUniqueId());
        if (since != null && isSlingshot(player)) {
            shoot(player, Math.min(1, (now - since) / (double) FULL_MILLIS));
        }
    }

    void shoot(Player player, double loaded) {
        double power = Math.max(0, Math.min(10, getConfig().getDouble("power", 3.5)));
        Vector way = player.getLocation().getDirection().multiply(power * loaded);
        // Always a little up, or the ground stops the flight at once
        way.setY(Math.max(way.getY(), 0.4 * loaded + 0.2));
        player.setVelocity(way);
        player.playSound(player.getLocation(), Sound.ENTITY_SLIME_JUMP, 1, 0.6f);
        flying.put(player.getUniqueId(), System.currentTimeMillis() + 20_000);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            Long until = flying.remove(event.getEntity().getUniqueId());
            if (until != null && until > System.currentTimeMillis()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        loading.remove(event.getPlayer().getUniqueId());
        flying.remove(event.getPlayer().getUniqueId());
    }
}
