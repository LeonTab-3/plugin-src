package com.leontab.doublejump;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Pressing jump in the air only reaches the server from players who may fly. So players who stand on the ground
 * are allowed to fly, and the attempt becomes a jump.
 */
public class DoubleJumpPlugin extends JavaPlugin implements Listener {

    private NamespacedKey offKey;
    private double forward;
    private double up;
    private long cooldownMillis;
    private boolean preventFallDamage;
    // Players who may only fly because of this plugin
    private final Set<UUID> ready = new HashSet<>();
    private final Map<UUID, Long> nextJump = new HashMap<>();
    private final Set<UUID> safeFall = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        offKey = new NamespacedKey(this, "off");
        forward = Math.max(0, Math.min(3, getConfig().getDouble("forward", 0.8)));
        up = Math.max(0, Math.min(3, getConfig().getDouble("up", 0.7)));
        cooldownMillis = Math.max(0, getConfig().getLong("cooldown-seconds", 3)) * 1000;
        preventFallDamage = getConfig().getBoolean("prevent-fall-damage", true);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::update), 2, 2);
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(this::takeAway);
    }

    private static boolean isSurvival(Player player) {
        return player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE;
    }

    private boolean isTurnedOff(Player player) {
        return player.getPersistentDataContainer().has(offKey, PersistentDataType.BYTE);
    }

    private void update(Player player) {
        if (!isSurvival(player) || !player.hasPermission("doublejump.use") || isTurnedOff(player)) {
            takeAway(player);
        } else if (!player.getAllowFlight() && player.isOnGround() && !player.isGliding()
                && nextJump.getOrDefault(player.getUniqueId(), 0L) <= System.currentTimeMillis()) {
            ready.add(player.getUniqueId());
            player.setAllowFlight(true);
        }
    }

    private void takeAway(Player player) {
        // In creative mode flying belongs to the game mode
        if (ready.remove(player.getUniqueId()) && isSurvival(player)) {
            player.setAllowFlight(false);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can jump.");
            return true;
        }
        if (isTurnedOff(player)) {
            player.getPersistentDataContainer().remove(offKey);
            player.sendMessage(ChatColor.GREEN + "Double jump is on. Press jump again in the air.");
        } else {
            player.getPersistentDataContainer().set(offKey, PersistentDataType.BYTE, (byte) 1);
            takeAway(player);
            player.sendMessage(ChatColor.YELLOW + "Double jump is off.");
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (!event.isFlying() || !isSurvival(player) || !ready.contains(player.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        takeAway(player);
        nextJump.put(player.getUniqueId(), System.currentTimeMillis() + cooldownMillis);
        Vector direction = player.getLocation().getDirection().setY(0);
        // Straight up or down there is no forward
        if (direction.lengthSquared() > 0.0001) {
            direction.normalize().multiply(forward);
        }
        player.setVelocity(direction.setY(up));
        player.setFallDistance(0);
        player.playSound(player.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 0.5f, 1.5f);
        if (preventFallDamage) {
            safeFall.add(player.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFall(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL && safeFall.remove(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        takeAway(event.getPlayer());
        nextJump.remove(event.getPlayer().getUniqueId());
        safeFall.remove(event.getPlayer().getUniqueId());
    }
}
