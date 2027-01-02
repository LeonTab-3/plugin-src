package com.leontab.stickybomb;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.BiConsumer;

/** Watches a special item that players throw and tells where it lands. The item has to be a snowball. */
class Thrown implements Listener {

    private final SpecialItem item;
    private final NamespacedKey key;
    private final BiConsumer<Location, Player> landing;

    Thrown(JavaPlugin plugin, SpecialItem item, BiConsumer<Location, Player> landing) {
        this.item = item;
        this.landing = landing;
        key = new NamespacedKey(plugin, "thrown");
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Snowball ball && ball.getShooter() instanceof Player player
                && (item.is(ball.getItem()) || item.is(player.getInventory().getItemInMainHand()))) {
            ball.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        }
    }

    @EventHandler
    public void onLand(ProjectileHitEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(key, PersistentDataType.BYTE)
                && event.getEntity().getShooter() instanceof Player player) {
            landing.accept(event.getEntity().getLocation(), player);
        }
    }
}
