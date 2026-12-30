package com.leontab.inventoryrestore;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InventoryRestorePlugin extends JavaPlugin implements Listener {

    private DataFile data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "deaths.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        List<ItemStack> items = new ArrayList<>();
        // Only what really was lost
        for (ItemStack item : event.getDrops()) {
            if (item != null && !item.getType().isAir()) {
                items.add(item.clone());
            }
        }
        if (items.isEmpty()) {
            return;
        }
        String path = event.getEntity().getUniqueId().toString();
        ConfigurationSection player = data.yaml.getConfigurationSection(path);
        if (player == null) {
            player = data.yaml.createSection(path);
        }
        // The numbers go up, so a death keeps its number
        int number = data.yaml.getInt("next", 1);
        data.yaml.set("next", number + 1);
        Location place = event.getEntity().getLocation();
        player.set(number + ".time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM. HH:mm")));
        player.set(number + ".place", place.getWorld().getName() + " " + place.getBlockX() + " " + place.getBlockY()
                + " "
                + place.getBlockZ());
        player.set(number + ".items", items);
        List<String> numbers = List.copyOf(player.getKeys(false));
        int most = Math.max(1, Math.min(50, getConfig().getInt("deaths", 5)));
        for (int i = 0; i < numbers.size() - most; i++) {
            player.set(numbers.get(i), null);
        }
        data.save();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1 || args.length > 2) {
            return false;
        }
        Player player = getServer().getPlayerExact(args[0]);
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        ConfigurationSection deaths = data.yaml.getConfigurationSection(player.getUniqueId().toString());
        if (deaths == null || deaths.getKeys(false).isEmpty()) {
            sender.sendMessage(ChatColor.RED + "No lost items of " + player.getName() + " are saved.");
        } else if (args.length == 1) {
            sender.sendMessage(ChatColor.GOLD + "Deaths of " + player.getName() + ":");
            for (String number : deaths.getKeys(false)) {
                sender.sendMessage(ChatColor.YELLOW + number + ": " + deaths.getString(number + ".time") + ", "
                        + deaths.getString(number + ".place") + ", " + deaths.getList(number + ".items").size()
                        + " stacks");
            }
        } else if (!args[1].matches("[0-9]{1,9}") || !deaths.isConfigurationSection(args[1])) {
            sender.sendMessage(ChatColor.RED + "There is no death with this number.");
        } else {
            for (Object item : deaths.getList(args[1] + ".items")) {
                if (item instanceof ItemStack stack) {
                    Items.give(player, stack);
                }
            }
            deaths.set(args[1], null);
            data.save();
            getLogger().info(sender.getName() + " gave back death " + args[1] + " to " + player.getName());
            sender.sendMessage(ChatColor.GREEN + player.getName() + " has the items back.");
            player.sendMessage(ChatColor.GREEN + "You got your lost items back.");
        }
        return true;
    }
}
