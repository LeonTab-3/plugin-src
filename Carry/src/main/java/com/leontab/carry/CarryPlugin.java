package com.leontab.carry;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

/** Sneak and right-click an animal with an empty hand, then do the same with a block to put it down. */
public class CarryPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(this::release);
    }

    private static Animals carriedBy(Player player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof Animals animal) {
                return animal;
            }
        }
        return null;
    }

    private static boolean wantsToCarry(Player player, EquipmentSlot hand) {
        return hand == EquipmentSlot.HAND && player.isSneaking()
                && player.getInventory().getItemInMainHand().getType().isAir();
    }

    // Protected areas cancel the click before this
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClickEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!(event.getRightClicked() instanceof Animals animal) || !wantsToCarry(player, event.getHand())
                || !player.hasPermission("carry.use")) {
            return;
        }
        if (animal instanceof Tameable pet && pet.isTamed() && !player.equals(pet.getOwner())) {
            player.sendMessage(ChatColor.RED + "This animal belongs to somebody else.");
        } else if (carriedBy(player) != null) {
            player.sendMessage(ChatColor.RED + "You can only carry one animal.");
        } else if (animal.isInsideVehicle() || !animal.getPassengers().isEmpty() || animal.isLeashed()) {
            player.sendMessage(ChatColor.RED + "This animal cannot be picked up right now.");
        } else if (player.addPassenger(animal)) {
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 0.5f);
            player.sendMessage(ChatColor.GREEN + "Sneak and right-click a block to put it down.");
        }
        event.setCancelled(true); // Otherwise a horse would open its inventory
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClickBlock(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || !wantsToCarry(player, event.getHand())) {
            return;
        }
        Animals animal = carriedBy(player);
        if (animal == null) {
            return;
        }
        event.setCancelled(true);
        Block free = block.getRelative(event.getBlockFace());
        // Under a ceiling or inside a wall the animal would suffocate
        if (free.getType().isSolid() || free.getRelative(BlockFace.UP).getType().isSolid()) {
            player.sendMessage(ChatColor.RED + "There is not enough room.");
            return;
        }
        player.removePassenger(animal);
        Location place = free.getLocation().add(0.5, 0, 0.5);
        place.setYaw(player.getLocation().getYaw());
        animal.teleport(place);
        animal.setFallDistance(0);
    }

    // The animal must not leave the server together with the player
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        release(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        release(event.getEntity());
    }

    private void release(Player player) {
        Animals animal = carriedBy(player);
        if (animal != null) {
            player.removePassenger(animal);
            animal.teleport(player.getLocation());
            animal.setFallDistance(0);
        }
    }
}
