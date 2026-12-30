package com.leontab.slimeboots;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class SlimeBootsPlugin extends JavaPlugin implements Listener {

    private static final double MAX_SPEED = 2.2;

    private SpecialItem boots;

    @Override
    public void onEnable() {
        boots = new SpecialItem(this, "slimeboots", Material.LEATHER_BOOTS, "Slime boots", "No fall damage",
                "Sneak to stop bouncing").craftedFrom(1, "   ", "BLB", "S S", Map.of('B', Material.SLIME_BLOCK, 'L',
                Material.LEATHER_BOOTS, 'S', Material.SLIME_BALL));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return boots.give(sender, args);
    }

    /** How fast somebody has to jump to come up again to 60 percent of the height. */
    static double speedFor(double blocks) {
        return Math.min(MAX_SPEED, Math.sqrt(2 * 0.08 * blocks * 0.6) * 1.1);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFall(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL || !(event.getEntity() instanceof Player player)
                || !boots.is(player.getInventory().getBoots())) {
            return;
        }
        event.setCancelled(true);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_SLIME_BLOCK_FALL, 1, 1);
        double height = player.getFallDistance();
        if (!player.isSneaking()) {
            // The landing itself would stop the player again in this tick
            getServer().getScheduler().runTask(this,
                    () -> player.setVelocity(player.getVelocity().setY(speedFor(height))));
        }
    }
}
