package com.leontab.invsee;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Opens the real inventory and not a copy, so items can neither get lost nor be doubled. */
public class InvSeePlugin extends JavaPlugin implements Listener {

    private final Map<UUID, UUID> watching = new HashMap<>(); // Who looks -> whose inventory

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Without the plugin, players without the permission could change something
    @Override
    public void onDisable() {
        for (UUID id : List.copyOf(watching.keySet())) {
            close(id);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player viewer)) {
            sender.sendMessage("Only players can open inventories.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        boolean enderChest = command.getName().equals("endersee");
        if (target == null) {
            viewer.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (target.equals(viewer) && !enderChest) {
            viewer.sendMessage(ChatColor.RED + "Just press E to see your own inventory.");
        } else {
            // Opening it closes what was open before, and that forgets the old target
            viewer.openInventory(enderChest ? target.getEnderChest() : target.getInventory());
            watching.put(viewer.getUniqueId(), target.getUniqueId());
        }
        return true;
    }

    private void protect(HumanEntity viewer, Cancellable event) {
        if (watching.containsKey(viewer.getUniqueId()) && !viewer.hasPermission("invsee.change")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        protect(event.getWhoClicked(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        protect(event.getWhoClicked(), event);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        watching.remove(event.getPlayer().getUniqueId());
    }

    // The items of a player who left are already saved, so later changes would be lost
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        UUID left = event.getPlayer().getUniqueId();
        for (Map.Entry<UUID, UUID> entry : Map.copyOf(watching).entrySet()) {
            if (entry.getValue().equals(left)) {
                close(entry.getKey());
            }
        }
        watching.remove(left);
    }

    private void close(UUID viewer) {
        Player player = Bukkit.getPlayer(viewer);
        if (player != null) {
            player.closeInventory();
        }
        watching.remove(viewer);
    }
}
