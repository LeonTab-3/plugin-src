package com.leontab.itemfilter;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class ItemFilterPlugin extends JavaPlugin implements Listener {

    private static final int MAX_ITEMS = 50;

    private NamespacedKey filterKey; // The names of the items with commas between them

    @Override
    public void onEnable() {
        filterKey = new NamespacedKey(this, "filter");
        getServer().getPluginManager().registerEvents(this, this);
    }

    Set<String> filterOf(Player player) {
        String saved = player.getPersistentDataContainer().get(filterKey, PersistentDataType.STRING);
        return saved == null ? new TreeSet<>() : new TreeSet<>(List.of(saved.split(",")));
    }

    private void save(Player player, Set<String> filter) {
        if (filter.isEmpty()) {
            player.getPersistentDataContainer().remove(filterKey);
        } else {
            player.getPersistentDataContainer().set(filterKey, PersistentDataType.STRING, String.join(",", filter));
        }
    }

    private static String describe(String material) {
        return material.toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players pick up items.");
            return true;
        }
        Set<String> filter = filterOf(player);
        if (args.length == 0) {
            toggle(player, filter);
        } else if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            player.sendMessage(ChatColor.YELLOW + (filter.isEmpty() ? "You pick up everything."
                    : "You do not pick up: " + filter.stream().map(ItemFilterPlugin::describe)
                            .collect(Collectors.joining(", "))));
        } else if (args.length == 1 && args[0].equalsIgnoreCase("clear")) {
            save(player, Set.of());
            player.sendMessage(ChatColor.GREEN + "You pick up everything again.");
        } else {
            return false;
        }
        return true;
    }

    private void toggle(Player player, Set<String> filter) {
        Material type = player.getInventory().getItemInMainHand().getType();
        if (type.isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the item that you do not want to pick up.");
        } else if (filter.remove(type.name())) {
            save(player, filter);
            player.sendMessage(ChatColor.GREEN + "You pick up " + describe(type.name()) + " again.");
        } else if (filter.size() >= MAX_ITEMS) {
            player.sendMessage(ChatColor.RED + "Your filter is full. Empty it with /filter clear.");
        } else {
            filter.add(type.name());
            save(player, filter);
            player.sendMessage(ChatColor.YELLOW + "You no longer pick up " + describe(type.name())
                    + ". Hold it and use /filter again to change it.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        ItemStack item = event.getItem().getItemStack();
        // Enchanted, named and other special items are never filtered
        if (event.getEntity() instanceof Player player && !item.hasItemMeta()
                && filterOf(player).contains(item.getType().name())) {
            event.setCancelled(true);
        }
    }
}
