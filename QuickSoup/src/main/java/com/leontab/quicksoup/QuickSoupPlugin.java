package com.leontab.quicksoup;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;

public class QuickSoupPlugin extends JavaPlugin implements Listener {

    private static final Set<Material> SOUPS = Set.of(Material.MUSHROOM_STEW, Material.BEETROOT_SOUP);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        boolean isRightClick = event.getAction() == Action.RIGHT_CLICK_AIR
                || event.getAction() == Action.RIGHT_CLICK_BLOCK;
        if (!isRightClick || event.getItem() == null || !SOUPS.contains(event.getItem().getType())
                || event.useItemInHand() == Event.Result.DENY || !drink(event.getPlayer())) {
            return;
        }
        event.setCancelled(true);
        event.getPlayer().getInventory().setItem(event.getHand(), new ItemStack(Material.BOWL));
        event.getPlayer().playSound(event.getPlayer().getLocation(), Sound.ENTITY_GENERIC_DRINK, 1, 1);
    }

    /** Returns false if the player needs nothing. */
    boolean drink(Player player) {
        double most = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        if (player.getHealth() < most) {
            double health = Math.max(0.5, getConfig().getDouble("health", 7));
            player.setHealth(Math.min(most, player.getHealth() + health));
        } else if (player.getFoodLevel() < 20) {
            player.setFoodLevel(Math.min(20, player.getFoodLevel() + Math.max(1, getConfig().getInt("food", 6))));
            player.setSaturation(Math.min(player.getFoodLevel(), player.getSaturation() + 7));
        } else {
            return false;
        }
        return true;
    }
}
