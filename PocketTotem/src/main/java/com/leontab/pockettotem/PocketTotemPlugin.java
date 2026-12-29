package com.leontab.pockettotem;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class PocketTotemPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    // The server also asks when there is no totem in the hands. Then the event is cancelled and has no hand.
    @EventHandler(priority = EventPriority.HIGH)
    public void onDeadlyDamage(EntityResurrectEvent event) {
        if (!event.isCancelled() || event.getHand() != null || !(event.getEntity() instanceof Player player)
                || !player.hasPermission("pockettotem.use")) {
            return;
        }
        int slot = player.getInventory().first(Material.TOTEM_OF_UNDYING);
        if (slot < 0) {
            return;
        }
        event.setCancelled(false);
        ItemStack totem = player.getInventory().getItem(slot);
        totem.setAmount(totem.getAmount() - 1);
        player.getInventory().setItem(slot, totem.getAmount() > 0 ? totem : null);
    }
}
