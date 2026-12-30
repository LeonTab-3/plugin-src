package com.leontab.anticheat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRiptideEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Compares what players do with what the game allows. Every check gives lag some room. */
public class AntiCheatPlugin extends JavaPlugin implements Listener {

    private static final long REMEMBER_MILLIS = 300_000;
    private static final int ALERT_EVERY = 5;

    private final Map<UUID, Movement> movements = new HashMap<>();
    private final Map<UUID, Deque<Long>> clicks = new HashMap<>();
    private final Map<UUID, Map<String, Deque<Long>>> alerts = new HashMap<>();
    // Breaking a block also swings the arm all the time
    private final Set<UUID> digging = new HashSet<>();
    private double maxSpeed;
    private double maxReach;
    private int maxClicks;
    private int kickAt;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxSpeed = Math.max(8, getConfig().getDouble("max-speed", 10));
        maxReach = Math.max(3.1, getConfig().getDouble("max-reach", 3.7));
        maxClicks = Math.max(5, getConfig().getInt("max-clicks", 18));
        kickAt = Math.max(0, getConfig().getInt("kick-at", 30));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        Player player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        StringBuilder text = new StringBuilder();
        alerts.getOrDefault(player.getUniqueId(), Map.of()).forEach((check, times) -> {
            if (countRecent(times) > 0) {
                text.append(' ').append(check).append(": ").append(times.size());
            }
        });
        sender.sendMessage(ChatColor.YELLOW + player.getName() + " in the last five minutes:"
                + (text.isEmpty() ? " nothing" : text));
        return true;
    }

    private static int countRecent(Deque<Long> times) {
        long now = System.currentTimeMillis();
        times.removeIf(time -> time < now - REMEMBER_MILLIS);
        return times.size();
    }

    private boolean isChecked(Player player, String check) {
        return getConfig().getBoolean("checks." + check, true) && !player.hasPermission("anticheat.bypass")
                && (player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE);
    }

    private void alert(Player player, String check) {
        Map<String, Deque<Long>> all = alerts.computeIfAbsent(player.getUniqueId(), id -> new HashMap<>());
        Deque<Long> times = all.computeIfAbsent(check, name -> new ArrayDeque<>());
        times.add(System.currentTimeMillis());
        int count = countRecent(times);
        if (count == 1 || count % ALERT_EVERY == 0) {
            String text = ChatColor.RED + "[AntiCheat] " + player.getName() + " may be cheating: " + check + " ("
                    + count + "x, ping " + player.getPing() + ")";
            getLogger().info(ChatColor.stripColor(text));
            for (Player member : Bukkit.getOnlinePlayers()) {
                if (member.hasPermission("anticheat.alerts")) {
                    member.sendMessage(text);
                }
            }
        }
        if (kickAt > 0 && all.values().stream().mapToInt(AntiCheatPlugin::countRecent).sum() >= kickAt) {
            alerts.remove(player.getUniqueId());
            // Not in the middle of the event that caused it
            getServer().getScheduler().runTask(this, () -> player.kickPlayer("Please play without cheats."));
        }
    }

    private Movement movementOf(Player player) {
        return movements.computeIfAbsent(player.getUniqueId(), id -> new Movement());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        Movement movement = movementOf(player);
        if (to == null || !to.getWorld().equals(event.getFrom().getWorld()) || player.getAllowFlight()
                || player.isGliding() || player.isInsideVehicle() || player.isDead()
                || player.hasPotionEffect(PotionEffectType.LEVITATION) || player.hasPotionEffect(PotionEffectType.JUMP)
                || player.hasPotionEffect(PotionEffectType.SLOW_FALLING)
                || player.hasPotionEffect(PotionEffectType.DOLPHINS_GRACE)
                || System.currentTimeMillis() < movement.freeUntil) {
            movement.forget();
            return;
        }
        PotionEffect speed = player.getPotionEffect(PotionEffectType.SPEED);
        double limit = maxSpeed * Math.max(1, player.getWalkSpeed() / 0.2)
                * (1 + 0.2 * (speed == null ? 0 : speed.getAmplifier() + 1));
        String problem = movement.check(event.getFrom(), to, limit);
        if (problem != null && isChecked(player, problem) && !(problem.equals("fly") && isOnEntity(player))) {
            alert(player, problem);
            if (movement.safePlace != null) {
                event.setTo(movement.safePlace.clone());
            }
        }
        if (problem != null) {
            movement.reset();
        }
    }

    /** Players can stand on boats and shulkers, which are no blocks. */
    private static boolean isOnEntity(Player player) {
        return player.getNearbyEntities(1, 2, 1).stream()
                .anyMatch(entity -> entity instanceof Boat || entity instanceof Shulker);
    }

    /** Something else moves the player now, so the checks wait. */
    private void letGo(Player player, long millis) {
        Movement movement = movementOf(player);
        movement.freeUntil = Math.max(movement.freeUntil, System.currentTimeMillis() + millis);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVelocity(PlayerVelocityEvent event) {
        letGo(event.getPlayer(), 3000);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRiptide(PlayerRiptideEvent event) {
        letGo(event.getPlayer(), 5000);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGlide(EntityToggleGlideEvent event) {
        if (event.getEntity() instanceof Player player) {
            letGo(player, 3000);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        movementOf(event.getPlayer()).safePlace = null;
        letGo(event.getPlayer(), 1500);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !isChecked(player, "reach")) {
            return;
        }
        // The enemy has moved on since the player saw them
        double allowed = maxReach + Math.min(1, player.getPing() / 200.0);
        if (distance(player.getEyeLocation().toVector(), event.getEntity().getBoundingBox()) > allowed) {
            event.setCancelled(true);
            alert(player, "reach");
        }
    }

    /** The way from a point to the closest side of a box. */
    static double distance(Vector point, BoundingBox box) {
        double x = Math.max(0, Math.max(box.getMinX() - point.getX(), point.getX() - box.getMaxX()));
        double y = Math.max(0, Math.max(box.getMinY() - point.getY(), point.getY() - box.getMaxY()));
        double z = Math.max(0, Math.max(box.getMinZ() - point.getZ(), point.getZ() - box.getMaxZ()));
        return Math.sqrt(x * x + y * y + z * z);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDig(BlockDamageEvent event) {
        digging.add(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onStopDigging(BlockDamageAbortEvent event) {
        digging.remove(event.getPlayer().getUniqueId());
        clicks.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBreak(BlockBreakEvent event) {
        digging.remove(event.getPlayer().getUniqueId());
        clicks.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onSwing(PlayerAnimationEvent event) {
        Player player = event.getPlayer();
        if (!digging.contains(player.getUniqueId())) {
            Deque<Long> times = clicks.computeIfAbsent(player.getUniqueId(), id -> new ArrayDeque<>());
            long now = System.currentTimeMillis();
            times.add(now);
            times.removeIf(time -> time < now - 1000);
            if (times.size() > maxClicks && isChecked(player, "clicks")) {
                times.clear();
                alert(player, "clicks");
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        movements.remove(id);
        clicks.remove(id);
        alerts.remove(id);
        digging.remove(id);
    }
}
