package com.leontab.itemfinder;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.ShulkerBox;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ItemFinderPlugin extends JavaPlugin {

    static int count(ItemStack[] items, Material type) {
        int count = 0;
        for (ItemStack item : items) {
            if (item == null) {
                continue;
            }
            count += item.getType() == type ? item.getAmount() : 0;
            if (item.getItemMeta() instanceof BlockStateMeta meta && meta.hasBlockState()
                    && meta.getBlockState() instanceof ShulkerBox box) {
                count += count(box.getInventory().getContents(), type);
            } else if (item.getItemMeta() instanceof BundleMeta bundle) {
                count += count(bundle.getItems().toArray(new ItemStack[0]), type);
            }
        }
        return count;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        Material type = Material.matchMaterial(args[0]);
        if (type == null || type.isAir()) {
            sender.sendMessage(ChatColor.RED + "There is no item called " + args[0] + ".");
            return true;
        }
        Map<String, Integer> found = new LinkedHashMap<>();
        Map<String, Integer> inEnderChest = new HashMap<>();
        for (Player player : getServer().getOnlinePlayers()) {
            int own = count(player.getInventory().getContents(), type);
            int ender = count(player.getEnderChest().getContents(), type);
            if (own + ender > 0) {
                found.put(player.getName(), own + ender);
                inEnderChest.put(player.getName(), ender);
            }
        }
        String name = type.getKey().getKey().replace('_', ' ');
        sender.sendMessage(ChatColor.GOLD + (found.isEmpty() ? "Nobody has " + name + "." : "Who has " + name + ":"));
        found.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).forEach(entry -> {
            int ender = inEnderChest.get(entry.getKey());
            sender.sendMessage(ChatColor.YELLOW + entry.getKey() + ": " + entry.getValue()
                    + (ender > 0 ? " (" + ender + " in the ender chest)" : ""));
        });
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String begin = args[0].toLowerCase(Locale.ROOT);
        return Arrays.stream(Material.values()).filter(type -> !type.isLegacy() && type.isItem())
                .map(type -> type.getKey().getKey()).filter(name -> name.startsWith(begin)).limit(50).toList();
    }
}
