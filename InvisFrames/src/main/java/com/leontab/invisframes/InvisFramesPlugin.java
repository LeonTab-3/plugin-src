package com.leontab.invisframes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

/** Right-click a frame with shears while sneaking. */
public class InvisFramesPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !player.isSneaking()
                || !(event.getRightClicked() instanceof ItemFrame frame)
                || player.getInventory().getItemInMainHand().getType() != Material.SHEARS
                || !player.hasPermission("invisframes.use")) {
            return;
        }
        event.setCancelled(true); // Otherwise the item would turn
        if (frame.isVisible() && frame.getItem().getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Put an item into the frame first, or you will never find it again.");
            return;
        }
        frame.setVisible(!frame.isVisible());
        player.sendMessage(frame.isVisible() ? ChatColor.YELLOW + "The frame is visible again."
                : ChatColor.GREEN + "The frame is invisible.");
    }

    // An empty invisible frame would be impossible to find
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemRemoved(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof ItemFrame frame && !frame.isVisible()) {
            getServer().getScheduler().runTask(this, () -> {
                if (frame.isValid() && frame.getItem().getType().isAir()) {
                    frame.setVisible(true);
                }
            });
        }
    }
}
