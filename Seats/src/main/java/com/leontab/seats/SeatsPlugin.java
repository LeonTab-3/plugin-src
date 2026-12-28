package com.leontab.seats;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

/** A seat is an invisible armor stand that the player rides on. */
public class SeatsPlugin extends JavaPlugin implements Listener {

    private final Map<Block, ArmorStand> seats = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::removeEmptySeats, 10, 10);
    }

    @Override
    public void onDisable() {
        seats.values().forEach(Entity::remove);
        seats.clear();
    }

    boolean isTaken(Block block) {
        return seats.containsKey(block);
    }

    // Standing up only leaves the armor stand, so it is cleaned up here
    private void removeEmptySeats() {
        seats.values().removeIf(seat -> {
            if (seat.isValid() && !seat.getPassengers().isEmpty()) {
                return false;
            }
            seat.remove();
            return true;
        });
    }

    // Runs late, so that plugins that protect land can forbid it first
    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        // With an item in the hand, the player probably wants to build
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || event.getHand() != EquipmentSlot.HAND
                || event.useInteractedBlock() == Event.Result.DENY || event.getItem() != null
                || player.isSneaking() || player.isInsideVehicle() || player.getGameMode() == GameMode.SPECTATOR
                || !(block.getBlockData() instanceof Stairs stairs) || stairs.getHalf() == Bisected.Half.TOP
                || !block.getRelative(BlockFace.UP).getType().isAir() || isTaken(block)
                || player.getLocation().distance(block.getLocation()) > 4) {
            return;
        }
        event.setCancelled(true);
        sit(player, block, stairs.getFacing());
    }

    private void sit(Player player, Block block, BlockFace back) {
        Location location = block.getLocation().add(0.5, 0.3, 0.5);
        // The high side of the stairs is the back of the chair
        location.setDirection(back.getOppositeFace().getDirection());
        ArmorStand seat = block.getWorld().spawn(location, ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(true); // No size, so it is in nobody's way
            stand.setInvulnerable(true);
            stand.setPersistent(false); // Never saved with the world, not even after a crash
        });
        seat.addPassenger(player);
        seats.put(block, seat);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        ArmorStand seat = seats.remove(event.getBlock());
        if (seat != null) {
            seat.remove();
        }
    }

    // Otherwise the player would be saved together with the seat
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Entity vehicle = event.getPlayer().getVehicle();
        if (vehicle != null && seats.containsValue(vehicle)) {
            event.getPlayer().leaveVehicle();
            removeEmptySeats();
        }
    }
}
