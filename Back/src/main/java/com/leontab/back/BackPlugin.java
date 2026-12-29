package com.leontab.back;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BackPlugin extends JavaPlugin implements Listener {

    // Shorter teleports are not worth going back
    private static final int MIN_DISTANCE = 10;

    private final Map<UUID, Location> places = new HashMap<>();
    private final Map<UUID, BukkitTask> waiting = new HashMap<>();
    private boolean deaths;
    private boolean teleports;
    private int waitSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        deaths = getConfig().getBoolean("deaths", true);
        teleports = getConfig().getBoolean("teleports", true);
        waitSeconds = Math.max(0, getConfig().getInt("wait-seconds", 3));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can go back.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        Location place = places.get(player.getUniqueId());
        if (place == null || !place.isWorldLoaded()) {
            player.sendMessage(ChatColor.RED + "There is no place to go back to.");
            return true;
        }
        if (place.getY() < place.getWorld().getMinHeight()) {
            player.sendMessage(ChatColor.RED + "You fell out of the world there. Better stay here.");
            return true;
        }
        cancelTeleport(player, null);
        if (waitSeconds == 0) {
            teleport(player, place);
            return true;
        }
        player.sendMessage(ChatColor.YELLOW + "Do not move for " + waitSeconds + " seconds.");
        waiting.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> {
            waiting.remove(player.getUniqueId());
            teleport(player, place);
        }, waitSeconds * 20L));
        return true;
    }

    private void teleport(Player player, Location place) {
        if (place.isWorldLoaded() && !player.isDead() && player.teleport(place)) {
            player.sendMessage(ChatColor.GREEN + "You are back.");
        }
    }

    private void cancelTeleport(Player player, String reason) {
        BukkitTask task = waiting.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            if (reason != null) {
                player.sendMessage(ChatColor.RED + reason);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (deaths) {
            places.put(event.getEntity().getUniqueId(), event.getEntity().getLocation());
            event.getEntity().sendMessage(ChatColor.YELLOW + "Use /back to return to where you died.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        boolean wanted = event.getCause() == PlayerTeleportEvent.TeleportCause.COMMAND
                || event.getCause() == PlayerTeleportEvent.TeleportCause.PLUGIN;
        Location from = event.getFrom();
        Location to = event.getTo();
        // A dead player is on the way to the respawn. The place of the death is more important.
        if (!teleports || !wanted || to == null || event.getPlayer().isDead()
                || from.getWorld().equals(to.getWorld()) && from.distance(to) < MIN_DISTANCE) {
            return;
        }
        places.put(event.getPlayer().getUniqueId(), from.clone());
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!waiting.isEmpty() && event.getTo() != null
                && !event.getFrom().toVector().equals(event.getTo().toVector())) {
            cancelTeleport(event.getPlayer(), "You moved, so you stay here.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            cancelTeleport(player, "You were hurt, so you stay here.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancelTeleport(event.getPlayer(), null);
        places.remove(event.getPlayer().getUniqueId());
    }
}
