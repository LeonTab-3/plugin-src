package com.leontab.jumppads;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** A jump pad is a slime block with any pressure plate on top. */
public class JumpPadsPlugin extends JavaPlugin implements Listener {

    // Longer than any flight. After that, falling hurts again.
    private static final long SAFE_MILLIS = 10_000;

    private final Map<UUID, Long> launched = new HashMap<>();
    private double forward;
    private double up;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // The server does not allow players to be faster than about 4
        forward = Math.max(0, Math.min(3.5, getConfig().getDouble("forward", 1.5)));
        up = Math.max(0, Math.min(3.5, getConfig().getDouble("up", 1.0)));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onStep(PlayerInteractEvent event) {
        Block plate = event.getClickedBlock();
        if (event.getAction() != Action.PHYSICAL || plate == null
                || event.useInteractedBlock() == Event.Result.DENY
                || !Tag.PRESSURE_PLATES.isTagged(plate.getType())
                || plate.getRelative(BlockFace.DOWN).getType() != Material.SLIME_BLOCK) {
            return;
        }
        event.setCancelled(true); // Otherwise the plate stays pressed and clicks
        Player player = event.getPlayer();
        // Only the direction counts, not whether the player looks up or down
        double yaw = Math.toRadians(player.getLocation().getYaw());
        player.setVelocity(new Vector(-Math.sin(yaw) * forward, up, Math.cos(yaw) * forward));
        launched.put(player.getUniqueId(), System.currentTimeMillis());
        player.playSound(player.getLocation(), Sound.ENTITY_SLIME_JUMP, 1, 1);
    }

    @EventHandler(ignoreCancelled = true)
    public void onLand(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }
        Long time = launched.remove(event.getEntity().getUniqueId());
        if (time != null && System.currentTimeMillis() - time <= SAFE_MILLIS) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        launched.remove(event.getPlayer().getUniqueId());
    }
}
