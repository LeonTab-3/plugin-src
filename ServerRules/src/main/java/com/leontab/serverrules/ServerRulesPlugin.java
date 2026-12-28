package com.leontab.serverrules;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ServerRulesPlugin extends JavaPlugin implements Listener {

    private static final long REMINDER_MILLIS = 3000;

    private final Map<UUID, Long> remindedAt = new HashMap<>();
    private NamespacedKey acceptedKey; // The version of the rules that a player accepted
    private List<String> rules;
    private int version;
    private boolean required;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        acceptedKey = new NamespacedKey(this, "accepted");
        rules = getConfig().getStringList("rules");
        version = getConfig().getInt("version", 1);
        required = getConfig().getBoolean("required", true);
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean hasAccepted(Player player) {
        return player.getPersistentDataContainer()
                .getOrDefault(acceptedKey, PersistentDataType.INTEGER, Integer.MIN_VALUE) >= version;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            show(sender);
            return true;
        }
        if (args.length != 1 || !args[0].equalsIgnoreCase("accept")) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have to accept the rules.");
        } else if (hasAccepted(player)) {
            player.sendMessage(ChatColor.YELLOW + "You already accepted the rules.");
        } else {
            player.getPersistentDataContainer().set(acceptedKey, PersistentDataType.INTEGER, version);
            remindedAt.remove(player.getUniqueId());
            player.sendMessage(ChatColor.GREEN + "Thank you! Have fun.");
        }
        return true;
    }

    private void show(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "Our rules:");
        for (int i = 0; i < rules.size(); i++) {
            sender.sendMessage(ChatColor.GOLD + "" + (i + 1) + ". " + ChatColor.WHITE
                    + ChatColor.translateAlternateColorCodes('&', rules.get(i)));
        }
        if (sender instanceof Player player && !hasAccepted(player)) {
            sender.sendMessage(ChatColor.GREEN + "Accept them with /rules accept");
        }
    }

    @EventHandler(priority = EventPriority.HIGH) // Below the other messages
    public void onJoin(PlayerJoinEvent event) {
        if (!hasAccepted(event.getPlayer())) {
            show(event.getPlayer());
        }
    }

    private void stop(Player player, Cancellable event) {
        if (!required || hasAccepted(player)) {
            return;
        }
        event.setCancelled(true);
        long now = System.currentTimeMillis();
        if (now - remindedAt.getOrDefault(player.getUniqueId(), 0L) >= REMINDER_MILLIS) {
            remindedAt.put(player.getUniqueId(), now);
            player.sendMessage(ChatColor.RED + "Read the /rules and accept them with /rules accept");
        }
    }

    // Looking around and falling is fine, walking is not
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (to != null && (event.getFrom().getX() != to.getX() || event.getFrom().getZ() != to.getZ())) {
            stop(event.getPlayer(), event);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        stop(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        stop(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onUse(PlayerInteractEvent event) {
        stop(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        stop(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            stop(player, event);
        }
    }

    // Whoever cannot move must not be hurt either
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHurt(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player player && required && !hasAccepted(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remindedAt.remove(event.getPlayer().getUniqueId());
    }
}
