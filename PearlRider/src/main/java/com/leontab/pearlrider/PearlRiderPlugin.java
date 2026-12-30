package com.leontab.pearlrider;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class PearlRiderPlugin extends JavaPlugin implements Listener {

    private Toggle toggle;

    @Override
    public void onEnable() {
        toggle = new Toggle(this, true);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "Pearl riding");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof EnderPearl pearl && pearl.getShooter() instanceof Player player
                && toggle.isOn(player) && !player.isInsideVehicle() && !player.isGliding()) {
            // The pearl is not in the world yet
            getServer().getScheduler().runTask(this, () -> {
                if (pearl.isValid() && player.isOnline()) {
                    pearl.addPassenger(player);
                    pearl.setShooter(null); // The end of the ride is no teleport
                    player.setFallDistance(0);
                }
            });
        }
    }

    @EventHandler
    public void onHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof EnderPearl pearl)) {
            return;
        }
        for (Entity passenger : List.copyOf(pearl.getPassengers())) {
            passenger.setFallDistance(0);
            passenger.leaveVehicle();
            if (event.getHitBlock() != null && event.getHitBlockFace() != null) {
                Location place = event.getHitBlock().getRelative(event.getHitBlockFace()).getLocation();
                place = new Location(place.getWorld(), place.getX() + 0.5, place.getY(), place.getZ() + 0.5,
                        passenger.getLocation().getYaw(), passenger.getLocation().getPitch());
                passenger.teleport(place);
            }
        }
    }
}
