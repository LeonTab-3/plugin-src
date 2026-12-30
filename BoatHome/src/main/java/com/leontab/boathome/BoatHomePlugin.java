package com.leontab.boathome;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Boat;
import org.bukkit.entity.ChestBoat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPlaceEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class BoatHomePlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "owner");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(EntityPlaceEvent event) {
        if (event.getPlayer() != null && event.getEntity() instanceof Vehicle) {
            event.getEntity().getPersistentDataContainer().set(key, PersistentDataType.STRING,
                    event.getPlayer().getUniqueId().toString());
        }
    }

    /** Returns the item of an empty vehicle, or null if it is not taken back. */
    static ItemStack itemOf(Entity vehicle) {
        if (vehicle instanceof ChestBoat) {
            return null; // There may be something inside
        }
        if (vehicle instanceof Boat boat) {
            return new ItemStack(boat.getBoatMaterial());
        }
        return vehicle.getType() == EntityType.MINECART ? new ItemStack(Material.MINECART) : null;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExit(VehicleExitEvent event) {
        Vehicle vehicle = event.getVehicle();
        String owner = vehicle.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (!(event.getExited() instanceof Player player) || !player.getUniqueId().toString().equals(owner)
                || player.getInventory().getItemInMainHand().getType() == Material.STICK) {
            return;
        }
        getServer().getScheduler().runTask(this, () -> {
            ItemStack item = vehicle.isValid() && vehicle.isEmpty() && player.isOnline() ? itemOf(vehicle) : null;
            if (item != null) {
                vehicle.remove();
                for (ItemStack rest : player.getInventory().addItem(item).values()) {
                    player.getWorld().dropItem(player.getLocation(), rest);
                }
            }
        });
    }
}
