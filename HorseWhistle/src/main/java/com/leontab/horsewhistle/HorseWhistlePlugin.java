package com.leontab.horsewhistle;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class HorseWhistlePlugin extends JavaPlugin implements Listener {

    private static final int STAND_STILL_TICKS = 40;

    private NamespacedKey horseKey;
    private NamespacedKey placeKey;
    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        horseKey = new NamespacedKey(this, "horse");
        placeKey = new NamespacedKey(this, "place");
        cooldown = new Cooldown(getConfig().getDouble("wait-seconds", 20));
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Remembers the horse and where the player got off. */
    void remember(Player player, Entity horse) {
        if (horse instanceof Tameable tameable && player.equals(tameable.getOwner())) {
            Location place = horse.getLocation();
            player.getPersistentDataContainer().set(horseKey, PersistentDataType.STRING,
                    horse.getUniqueId().toString());
            player.getPersistentDataContainer().set(placeKey, PersistentDataType.STRING, place.getWorld().getUID() + ","
                    + (place.getBlockX() >> 4) + "," + (place.getBlockZ() >> 4));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLeave(VehicleExitEvent event) {
        if (event.getExited() instanceof Player player && event.getVehicle() instanceof AbstractHorse horse) {
            remember(player, horse);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEnter(VehicleEnterEvent event) {
        if (event.getEntered() instanceof Player player && event.getVehicle() instanceof AbstractHorse horse) {
            remember(player, horse);
        }
    }

    Entity findHorse(Player player) {
        String id = player.getPersistentDataContainer().get(horseKey, PersistentDataType.STRING);
        String place = player.getPersistentDataContainer().get(placeKey, PersistentDataType.STRING);
        if (id == null || place == null) {
            return null;
        }
        Entity horse = Bukkit.getEntity(UUID.fromString(id));
        String[] parts = place.split(",");
        if (horse == null && player.getWorld().getUID().toString().equals(parts[0])) {
            // Loads the place where the horse was left
            for (Entity entity : player.getWorld().getChunkAt(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]))
                    .getEntities()) {
                if (entity.getUniqueId().toString().equals(id)) {
                    return entity;
                }
            }
        }
        return horse;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a horse.");
            return true;
        }
        Entity horse = findHorse(player);
        if (horse == null || horse.isDead() || !horse.getWorld().equals(player.getWorld())) {
            player.sendMessage(ChatColor.RED + "Your horse does not hear you.");
        } else if (!horse.getPassengers().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Somebody is riding it.");
        } else if (player.isInsideVehicle()) {
            player.sendMessage(ChatColor.RED + "Get off first.");
        } else if (cooldown.use(player)) {
            horse.setFallDistance(0);
            horse.teleport(player.getLocation());
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_HORSE_AMBIENT, 1, 1);
            player.sendMessage(ChatColor.GREEN + "Here it is!");
        }
        return true;
    }
}
