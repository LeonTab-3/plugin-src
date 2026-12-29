package com.leontab.pets;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerLeashEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Pets are only for show: they cannot be hurt, fed, milked or used for anything. */
public class PetsPlugin extends JavaPlugin implements Listener {

    private static final int MAX_NAME = 24;
    private static final double NEAR = 3; // The pet stays where it is
    private static final double FAR = 14; // The pet comes with a teleport

    private final Map<UUID, Animals> pets = new HashMap<>();
    private NamespacedKey kindKey; // On players, so that the pet comes back after joining
    private NamespacedKey nameKey;

    @Override
    public void onEnable() {
        kindKey = new NamespacedKey(this, "kind");
        nameKey = new NamespacedKey(this, "name");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::moveAll, 10, 10);
    }

    @Override
    public void onDisable() {
        pets.values().forEach(Entity::remove);
        pets.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can have a pet.");
            return true;
        }
        if (args.length == 0) {
            return false;
        }
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (args.length == 1 && args[0].equalsIgnoreCase("off")) {
            data.remove(kindKey);
            data.remove(nameKey);
            sendAway(player);
            player.sendMessage(ChatColor.YELLOW + "You have no pet now.");
            return true;
        }
        Kind kind = Kind.find(args[0]);
        if (kind == null) {
            return false;
        }
        String name = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        if (name.length() > MAX_NAME) {
            player.sendMessage(ChatColor.RED + "The name can have up to " + MAX_NAME + " characters.");
            return true;
        }
        data.set(kindKey, PersistentDataType.STRING, kind.name());
        data.set(nameKey, PersistentDataType.STRING, name.isEmpty() ? player.getName() + "'s pet"
                : ChatColor.translateAlternateColorCodes('&', name));
        sendAway(player);
        call(player);
        player.sendMessage(ChatColor.GREEN + "Your pet is here!");
        return true;
    }

    Animals petOf(Player player) {
        return pets.get(player.getUniqueId());
    }

    private void sendAway(Player player) {
        Animals pet = pets.remove(player.getUniqueId());
        if (pet != null) {
            pet.remove();
        }
    }

    private static boolean canHaveAPet(Player player) {
        // A pet would give away where a player with /vanish is
        return !player.isDead() && player.getGameMode() != GameMode.SPECTATOR && !player.hasMetadata("vanished")
                && player.hasPermission("pets.use");
    }

    /** Brings the pet that the player has chosen, if there is one. */
    private void call(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        String chosen = data.get(kindKey, PersistentDataType.STRING);
        Kind kind = chosen == null ? null : Kind.find(chosen);
        if (kind == null || !canHaveAPet(player)) {
            return;
        }
        Animals pet = player.getWorld().spawn(player.getLocation(), kind.type, animal -> {
            animal.setBaby();
            animal.setAgeLock(true);
            animal.setInvulnerable(true);
            animal.setSilent(true);
            animal.setPersistent(false); // Never saved with the world, not even after a crash
            animal.setCustomName(data.get(nameKey, PersistentDataType.STRING));
            animal.setCustomNameVisible(true);
        });
        // Another plugin can forbid that animals appear
        if (pet.isValid()) {
            pets.put(player.getUniqueId(), pet);
        }
    }

    private void moveAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Animals pet = petOf(player);
            boolean lost = pet != null && (!pet.isValid() || !pet.getWorld().equals(player.getWorld())
                    || !canHaveAPet(player));
            if (lost) {
                sendAway(player);
            }
            if (pet == null || lost) {
                call(player);
            } else {
                follow(pet, player);
            }
        }
    }

    private static void follow(Animals pet, Player player) {
        // Without goals of its own it does not graze, run away or look for food
        Bukkit.getMobGoals().removeAllGoals(pet);
        double distance = pet.getLocation().distance(player.getLocation());
        if (distance > FAR && player.isOnGround()) {
            pet.teleport(player.getLocation());
        } else if (distance > NEAR) {
            pet.getPathfinder().moveTo(player, 1.4);
        } else {
            pet.getPathfinder().stopPathfinding();
        }
    }

    private boolean isPet(Entity entity) {
        return entity instanceof Animals && pets.containsValue(entity);
    }

    private void protect(Entity entity, Cancellable event) {
        if (isPet(entity)) {
            event.setCancelled(true);
        }
    }

    // Creative players can hurt invulnerable animals
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        protect(event.getEntity(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        protect(event.getRightClicked(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onLeash(PlayerLeashEntityEvent event) {
        protect(event.getEntity(), event);
    }

    // Eggs
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(EntityDropItemEvent event) {
        protect(event.getEntity(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        protect(event.getEntity(), event);
    }

    // Boats and minecarts collect animals
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEnterVehicle(VehicleEnterEvent event) {
        protect(event.getEntered(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPortal(EntityPortalEvent event) {
        protect(event.getEntity(), event);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        sendAway(event.getPlayer());
    }
}
