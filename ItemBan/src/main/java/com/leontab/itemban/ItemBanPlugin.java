package com.leontab.itemban;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class ItemBanPlugin extends JavaPlugin implements Listener {

    private final Set<Material> banned = new TreeSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String name : getConfig().getStringList("items")) {
            Material material = Material.matchMaterial(name);
            if (material == null) {
                getLogger().warning("The item \"" + name + "\" in the config.yml does not exist.");
            } else {
                banned.add(material);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 || args.length > 2 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("list")) {
            sender.sendMessage(ChatColor.YELLOW + "Forbidden: " + (banned.isEmpty() ? "nothing"
                    : banned.stream().map(ItemBanPlugin::nameOf).collect(Collectors.joining(", "))));
            return true;
        }
        if (!action.equals("add") && !action.equals("remove")) {
            return false;
        }
        Material material = args.length == 2 ? Material.matchMaterial(args[1])
                : sender instanceof Player player ? player.getInventory().getItemInMainHand().getType() : null;
        if (material == null || material.isAir() || !material.isItem()) {
            sender.sendMessage(ChatColor.RED + "This item does not exist.");
        } else if (action.equals("add") ? banned.add(material) : banned.remove(material)) {
            getConfig().set("items", banned.stream().map(ItemBanPlugin::nameOf).toList());
            saveConfig();
            sender.sendMessage(ChatColor.GREEN + nameOf(material) + " is "
                    + (action.equals("add") ? "forbidden" : "allowed") + " now.");
        } else {
            sender.sendMessage(ChatColor.RED + nameOf(material) + " already is "
                    + (action.equals("add") ? "forbidden." : "allowed."));
        }
        return true;
    }

    private static String nameOf(Material material) {
        return material.getKey().getKey();
    }

    private void check(Player player, ItemStack item, Cancellable event) {
        if (item != null && banned.contains(item.getType()) && !player.hasPermission("itemban.bypass")) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + nameOf(item.getType()) + " is forbidden on this server.");
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onUse(PlayerInteractEvent event) {
        check(event.getPlayer(), event.getItem(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        check(event.getPlayer(), event.getItemInHand(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            check(player, player.getInventory().getItemInMainHand(), event);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            check(player, event.getRecipe().getResult(), event);
        }
    }
}
