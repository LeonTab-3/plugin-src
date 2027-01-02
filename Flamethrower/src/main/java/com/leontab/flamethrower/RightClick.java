package com.leontab.flamethrower;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Consumer;

/** Runs something when a player right-clicks with a special item. */
class RightClick implements Listener {

    private final SpecialItem item;
    private final Cooldown cooldown;
    private final Consumer<Player> action;

    /** The cooldown is in seconds. */
    RightClick(JavaPlugin plugin, SpecialItem item, double cooldown, Consumer<Player> action) {
        this.item = item;
        this.cooldown = new Cooldown(cooldown);
        this.action = action;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        boolean isRightClick = event.getAction() == Action.RIGHT_CLICK_AIR
                || event.getAction() == Action.RIGHT_CLICK_BLOCK;
        // Plugins that protect a place deny the use of items there
        if (isRightClick && event.getHand() == EquipmentSlot.HAND && event.useItemInHand() != Event.Result.DENY
                && item.is(event.getItem())) {
            event.setCancelled(true);
            if (cooldown.use(event.getPlayer())) {
                action.accept(event.getPlayer());
            }
        }
    }
}
