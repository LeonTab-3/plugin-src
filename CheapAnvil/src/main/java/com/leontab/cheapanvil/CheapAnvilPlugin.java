package com.leontab.cheapanvil;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.plugin.java.JavaPlugin;

public class CheapAnvilPlugin extends JavaPlugin implements Listener {

    private int maxCost;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // From 40 on the client itself shows "Too expensive!"
        maxCost = Math.max(1, Math.min(39, getConfig().getInt("max-cost", 39)));
        getServer().getPluginManager().registerEvents(this, this);
    }

    int limit(int cost) {
        return Math.min(maxCost, cost);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepare(PrepareAnvilEvent event) {
        AnvilInventory anvil = event.getInventory();
        // The server takes the result away above this limit
        anvil.setMaximumRepairCost(Integer.MAX_VALUE);
        int cost = anvil.getRepairCost();
        if (limit(cost) < cost) {
            anvil.setRepairCost(limit(cost));
            // The server writes its own cost after this event
            getServer().getScheduler().runTask(this, () -> anvil.setRepairCost(limit(cost)));
        }
    }
}
