package com.leontab.homestone;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HomeStonePlugin extends JavaPlugin implements Listener {

    private final Map<UUID, BukkitTask> warmups = new HashMap<>();
    private final Map<UUID, Long> ready = new HashMap<>();
    private SpecialItem stone;
    private int warmupTicks;
    private long waitMillis;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        warmupTicks = Math.max(0, getConfig().getInt("warmup-seconds", 5)) * 20;
        waitMillis = Math.max(0, getConfig().getLong("wait-minutes", 10)) * 60_000;
        stone = new SpecialItem(this, "homestone", Material.HEART_OF_THE_SEA, "Home stone", "Right-click to go home",
                "Stand still until it works").craftedFrom(1, " A ", "APA", " A ", Map.of('A', Material.AMETHYST_SHARD,
                'P', Material.ENDER_PEARL));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return stone.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        if (!stone.is(event.getItem()) || event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        event.setCancelled(true);
        long left = ready.getOrDefault(id, 0L) - System.currentTimeMillis();
        if (warmups.containsKey(id)) {
            return;
        }
        if (left > 0) {
            player.sendMessage(ChatColor.RED + "The stone is still cold. Wait " + Times.format(left) + ".");
            return;
        }
        player.sendMessage(ChatColor.YELLOW + "Stand still. The stone gets warm.");
        warmups.put(id, getServer().getScheduler().runTaskLater(this, () -> {
            warmups.remove(id);
            goHome(player);
        }, warmupTicks));
    }

    private void goHome(Player player) {
        Location home = player.getBedSpawnLocation();
        if (home == null) {
            home = Bukkit.getWorlds().get(0).getSpawnLocation().add(0.5, 0, 0.5);
            player.sendMessage(ChatColor.YELLOW + "You have no bed, so you come to the spawn.");
        }
        player.leaveVehicle();
        if (player.teleport(home)) {
            ready.put(player.getUniqueId(), System.currentTimeMillis() + waitMillis);
            player.playSound(home, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
        }
    }

    private void interrupt(Player player) {
        BukkitTask task = warmups.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            player.sendMessage(ChatColor.RED + "You moved. The stone gets cold again.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        // Looking around is fine
        if (!warmups.isEmpty() && event.getTo() != null && event.getFrom().distanceSquared(event.getTo()) > 0.01) {
            interrupt(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            interrupt(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        interrupt(event.getPlayer());
    }
}
