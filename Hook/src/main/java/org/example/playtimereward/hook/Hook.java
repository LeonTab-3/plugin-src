package org.example.playtimereward.hook;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class Hook extends JavaPlugin implements Listener {

    // Minecraft does not handle higher speeds reliably
    private static final double MAX_STRENGTH = 3.9;

    private double pullStrength;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        pullStrength = Math.max(0, Math.min(MAX_STRENGTH, getConfig().getDouble("pull-strength", 1.5)));

        // Register events
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    // Listen for the player reeling in the fishing rod
    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        // IN_GROUND: the hook is stuck in a block, REEL_IN: it is in the air or in water
        if (event.getState() != PlayerFishEvent.State.REEL_IN && event.getState() != PlayerFishEvent.State.IN_GROUND) {
            return;
        }

        Player player = event.getPlayer();
        Vector pullDirection = event.getHook().getLocation().toVector().subtract(player.getLocation().toVector());

        // A zero vector cannot be normalized
        if (pullDirection.lengthSquared() < 0.01) {
            return;
        }

        // Set the player's velocity to pull them towards the hook
        player.setVelocity(pullDirection.normalize().multiply(pullStrength));
        player.sendMessage("You have been grappled!");
    }
}
