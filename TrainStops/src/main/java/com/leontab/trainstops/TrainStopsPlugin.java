package com.leontab.trainstops;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Minecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TrainStopsPlugin extends JavaPlugin implements Listener {

    private static final double SPEED = 0.4;

    private final Map<UUID, BukkitTask> waiting = new HashMap<>();
    private Material station;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        station = Material.matchMaterial(getConfig().getString("block", "GOLD_BLOCK"));
        if (station == null) {
            getLogger().warning("The block in the config.yml does not exist, using GOLD_BLOCK.");
            station = Material.GOLD_BLOCK;
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isStation(Block block) {
        return block.getType().name().endsWith("RAIL") && block.getRelative(BlockFace.DOWN).getType() == station;
    }

    @EventHandler
    public void onMove(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Minecart cart)
                || event.getFrom().getBlock().equals(event.getTo().getBlock())
                || waiting.containsKey(cart.getUniqueId()) || !isStation(event.getTo().getBlock())) {
            return;
        }
        Vector way = direction(event.getFrom(), event.getTo());
        int seconds = Math.max(1, Math.min(600, getConfig().getInt("seconds", 5)));
        cart.setVelocity(new Vector());
        cart.getPassengers().forEach(passenger -> passenger.sendMessage(ChatColor.GOLD + "The train leaves in "
                + seconds
                + " seconds."));
        waiting.put(cart.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> leave(cart, way),
                seconds * 20L));
    }

    /** One of the four ways, because rails do not go across. */
    static Vector direction(Location from, Location to) {
        double x = to.getX() - from.getX();
        double z = to.getZ() - from.getZ();
        return Math.abs(x) >= Math.abs(z) ? new Vector(Math.signum(x), 0, 0) : new Vector(0, 0, Math.signum(z));
    }

    private void leave(Minecart cart, Vector way) {
        if (cart.isValid()) {
            cart.setVelocity(way.clone().multiply(SPEED));
            cart.getWorld().playSound(cart.getLocation(), Sound.BLOCK_BELL_USE, 1, 1);
        }
        // It may only stop again at the next station
        getServer().getScheduler().runTaskLater(this, () -> waiting.remove(cart.getUniqueId()), 10);
    }

    /** Something could push it while it waits. */
    @EventHandler
    public void onPush(VehicleEntityCollisionEvent event) {
        if (waiting.containsKey(event.getVehicle().getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
