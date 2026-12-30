package com.leontab.muffler;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class MufflerPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking() || event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof Mob mob)) {
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        boolean isWool = hand.getType().name().endsWith("_WOOL");
        if (isWool == mob.isSilent() || !isWool && hand.getType() != Material.SHEARS) {
            return;
        }
        event.setCancelled(true);
        mob.setSilent(isWool);
        if (player.getGameMode() != GameMode.CREATIVE) {
            if (isWool) {
                hand.setAmount(hand.getAmount() - 1);
            } else {
                mob.getWorld().dropItemNaturally(mob.getLocation(), new ItemStack(Material.WHITE_WOOL));
            }
        }
        player.sendMessage(isWool ? ChatColor.YELLOW + "Psst! It is quiet now." : ChatColor.GREEN
                + "It can speak again.");
    }
}
