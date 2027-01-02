package com.leontab.deathcompass;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class DeathCompassPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;
    private double arrive;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        arrive = Math.max(1, getConfig().getDouble("arrive-blocks", 5));
        key = new NamespacedKey(this, "place");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check), 20, 20);
    }

    private ItemStack create(Location place) {
        ItemStack compass = new ItemStack(Material.COMPASS);
        CompassMeta meta = (CompassMeta) compass.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Here you died");
        meta.setLore(List.of(ChatColor.GRAY + "" + place.getBlockX() + ", " + place.getBlockY() + ", "
                + place.getBlockZ() + " in " + place.getWorld().getName()));
        meta.setLodestone(place);
        // There is no real lodestone at this place
        meta.setLodestoneTracked(false);
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, place.getWorld().getUID() + ","
                + place.getBlockX() + "," + place.getBlockY() + "," + place.getBlockZ());
        compass.setItemMeta(meta);
        return compass;
    }

    private String placeOf(ItemStack item) {
        return item == null || item.getType() != Material.COMPASS || !item.hasItemMeta() ? null
                : item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        // Old compasses must not lie around everywhere
        event.getDrops().removeIf(item -> placeOf(item) != null);
        event.getEntity().getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        // Coming back from the End is also a respawn
        if (!player.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            return;
        }
        player.getPersistentDataContainer().remove(key);
        ItemStack compass = create(player.getLocation());
        getServer().getScheduler().runTask(this, () -> {
            removeFrom(player);
            player.getInventory().addItem(compass);
        });
    }

    private void removeFrom(Player player) {
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            if (placeOf(player.getInventory().getItem(slot)) != null) {
                player.getInventory().setItem(slot, null);
            }
        }
    }

    private void check(Player player) {
        // By the slots, because remove does not look into the other hand
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            String text = placeOf(player.getInventory().getItem(slot));
            if (text != null && !player.isDead()) {
                String[] parts = text.split(",");
                Location place = player.getLocation();
                double x = place.getX() - Integer.parseInt(parts[1]);
                double y = place.getY() - Integer.parseInt(parts[2]);
                double z = place.getZ() - Integer.parseInt(parts[3]);
                if (place.getWorld().getUID().toString().equals(parts[0])
                        && x * x + y * y + z * z <= arrive * arrive) {
                    player.getInventory().setItem(slot, null);
                    player.sendMessage(ChatColor.YELLOW + "You are at the place where you died.");
                }
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (placeOf(event.getItemDrop().getItemStack()) != null) {
            event.getItemDrop().remove();
        }
    }
}
