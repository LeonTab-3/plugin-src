package com.leontab.armorstands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class ArmorStandsPlugin extends JavaPlugin implements Listener {

    private static final int MAX_NAME = 32;

    private final Map<UUID, Consumer<ArmorStand>> orders = new HashMap<>(); // For the next stand a player hits

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can hit an armor stand.");
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("name")) {
            String name = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
            if (name.length() > MAX_NAME) {
                player.sendMessage(ChatColor.RED + "The name can have up to " + MAX_NAME + " characters.");
                return true;
            }
            orders.put(player.getUniqueId(), stand -> {
                stand.setCustomName(ChatColor.translateAlternateColorCodes('&', name));
                stand.setCustomNameVisible(true);
            });
        } else {
            Change change = args.length == 1 ? Change.find(args[0]) : null;
            if (change == null) {
                return false;
            }
            orders.put(player.getUniqueId(), change::apply);
        }
        player.sendMessage(ChatColor.YELLOW + "Now hit an armor stand.");
        return true;
    }

    // HIGHEST and a hit instead of a click, so that plugins that protect land can forbid it first
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof ArmorStand stand) || !(event.getDamager() instanceof Player player)) {
            return;
        }
        Consumer<ArmorStand> order = orders.remove(player.getUniqueId());
        if (order != null) {
            event.setCancelled(true);
            order.accept(stand);
            player.sendMessage(ChatColor.GREEN + "The armor stand is changed.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        orders.remove(event.getPlayer().getUniqueId());
    }
}
