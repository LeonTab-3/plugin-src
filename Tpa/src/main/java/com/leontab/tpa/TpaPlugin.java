package com.leontab.tpa;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TpaPlugin extends JavaPlugin implements Listener {

    private record Request(UUID from, boolean here, long expiresAt) {
    }

    private final Map<UUID, Request> requests = new HashMap<>(); // Key: who has to answer
    private final Map<UUID, BukkitTask> waiting = new HashMap<>(); // Key: who is about to teleport
    private long requestMillis;
    private int waitSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        requestMillis = Math.max(5, getConfig().getLong("request-seconds", 60)) * 1000;
        waitSeconds = Math.max(0, getConfig().getInt("wait-seconds", 3));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can teleport.");
            return true;
        }
        switch (command.getName()) {
            case "tpa", "tpahere" -> {
                if (args.length != 1) {
                    return false;
                }
                ask(player, args[0], command.getName().equals("tpahere"));
            }
            case "tpaccept" -> answer(player, true);
            default -> answer(player, false);
        }
        return true;
    }

    private void ask(Player player, String targetName, boolean here) {
        Player target = Bukkit.getPlayerExact(targetName);
        // A vanished player must not be found out this way
        if (target == null || !player.canSee(target)) {
            player.sendMessage(ChatColor.RED + targetName + " is not online.");
            return;
        }
        if (target.equals(player)) {
            player.sendMessage(ChatColor.RED + "You are already here.");
            return;
        }
        requests.put(target.getUniqueId(),
                new Request(player.getUniqueId(), here, System.currentTimeMillis() + requestMillis));
        player.sendMessage(ChatColor.GREEN + "You asked " + target.getName() + ".");
        target.sendMessage(ChatColor.GOLD + player.getName()
                + (here ? " wants you to teleport to them." : " wants to teleport to you.")
                + " Answer with /tpaccept or /tpdeny.");
    }

    private void answer(Player player, boolean accepted) {
        Request request = requests.remove(player.getUniqueId());
        Player asker = request == null ? null : Bukkit.getPlayer(request.from());
        if (asker == null || request.expiresAt() <= System.currentTimeMillis()) {
            player.sendMessage(ChatColor.RED + "Nobody is waiting for your answer.");
            return;
        }
        if (!accepted) {
            player.sendMessage(ChatColor.YELLOW + "Request denied.");
            asker.sendMessage(ChatColor.RED + player.getName() + " denied your request.");
            return;
        }
        player.sendMessage(ChatColor.GREEN + "Request accepted.");
        asker.sendMessage(ChatColor.GREEN + player.getName() + " accepted your request.");
        startTeleport(request.here() ? player : asker, request.here() ? asker : player);
    }

    private void startTeleport(Player traveler, Player target) {
        cancelTeleport(traveler, null);
        if (waitSeconds == 0) {
            teleport(traveler, target);
            return;
        }
        traveler.sendMessage(ChatColor.YELLOW + "Do not move for " + waitSeconds + " seconds.");
        waiting.put(traveler.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> {
            waiting.remove(traveler.getUniqueId());
            teleport(traveler, target);
        }, waitSeconds * 20L));
    }

    private void teleport(Player traveler, Player target) {
        if (!target.isOnline() || target.isDead() || traveler.isDead()) {
            traveler.sendMessage(ChatColor.RED + "The teleport is not possible anymore.");
            return;
        }
        traveler.teleport(target.getLocation());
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

    // Looking around is fine, walking is not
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
        requests.remove(event.getPlayer().getUniqueId());
        cancelTeleport(event.getPlayer(), null);
    }
}
