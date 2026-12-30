package com.leontab.leashall;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class LeashAllPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean canLeash(Entity entity) {
        return entity instanceof Mob
                && getConfig().getStringList("forbidden").stream().noneMatch(entity.getType().name()::equalsIgnoreCase);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack lead = player.getInventory().getItemInMainHand();
        if (event.getHand() != EquipmentSlot.HAND || !player.isSneaking() || lead.getType() != Material.LEAD
                || !canLeash(event.getRightClicked())) {
            return;
        }
        Mob mob = (Mob) event.getRightClicked();
        if (mob.isLeashed()) {
            return;
        }
        // Otherwise the menu of a villager opens
        event.setCancelled(true);
        PlayerLeashEntityEvent leash = new PlayerLeashEntityEvent(mob, player, player, EquipmentSlot.HAND);
        getServer().getPluginManager().callEvent(leash);
        if (!leash.isCancelled() && mob.setLeashHolder(player) && player.getGameMode() != GameMode.CREATIVE) {
            lead.setAmount(lead.getAmount() - 1);
        }
    }
}
