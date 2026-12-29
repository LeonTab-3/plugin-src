package com.leontab.foreveryoung;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class ForeverYoungPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Animals animal) || animal.isAdult()) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getHand());
        if (item.getType() != Material.POISONOUS_POTATO) {
            if (animal.getAgeLock() && animal.isBreedItem(item)) {
                event.setCancelled(true); // Food would make it grow anyway
            }
            return;
        }
        event.setCancelled(true);
        if (animal instanceof Tameable pet && pet.getOwnerUniqueId() != null
                && !pet.getOwnerUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "This animal belongs to somebody else.");
            return;
        }
        boolean young = !animal.getAgeLock();
        animal.setAgeLock(young);
        if (player.getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
            player.getInventory().setItem(event.getHand(), item);
        }
        player.sendMessage(young ? ChatColor.GREEN + "This animal stays young forever."
                : ChatColor.YELLOW + "This animal grows up again.");
        animal.getWorld().playSound(animal.getLocation(), Sound.ENTITY_GENERIC_EAT, 1, 1);
    }
}
