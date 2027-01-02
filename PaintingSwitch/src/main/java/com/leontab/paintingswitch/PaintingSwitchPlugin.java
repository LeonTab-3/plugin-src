package com.leontab.paintingswitch;

import org.bukkit.Art;
import org.bukkit.ChatColor;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class PaintingSwitchPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** All others in the order in which they are tried. */
    static <T> List<T> others(List<T> all, T now, boolean backwards) {
        List<T> result = new ArrayList<>();
        int start = all.indexOf(now);
        for (int step = 1; step < all.size(); step++) {
            result.add(all.get(Math.floorMod(start + (backwards ? -step : step), all.size())));
        }
        return result;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!(event.getRightClicked() instanceof Painting painting) || event.getHand() != EquipmentSlot.HAND
                || !player.getInventory().getItemInMainHand().getType().isAir()
                || !player.hasPermission("paintingswitch.use")) {
            return;
        }
        // Whoever may not break the painting may not change it either
        HangingBreakByEntityEvent check = new HangingBreakByEntityEvent(painting, player,
                HangingBreakEvent.RemoveCause.ENTITY);
        getServer().getPluginManager().callEvent(check);
        if (check.isCancelled()) {
            return;
        }
        event.setCancelled(true);
        List<Art> all = new ArrayList<>();
        Registry.ART.forEach(all::add);
        for (Art art : others(all, painting.getArt(), player.isSneaking())) {
            if (painting.setArt(art)) {
                player.playSound(painting.getLocation(), Sound.ENTITY_PAINTING_PLACE, 1, 1);
                return;
            }
        }
        player.sendMessage(ChatColor.YELLOW + "No other picture fits here.");
    }
}
