package com.leontab.disenchanter;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;

public class DisenchanterPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have items.");
            return true;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        Enchantment enchantment = item.getEnchantments().keySet().stream().filter(type -> !type.isCursed())
                .min(Comparator.comparing(type -> type.getKey().getKey())).orElse(null);
        if (enchantment == null || item.getAmount() != 1) {
            player.sendMessage(ChatColor.RED + "Hold an enchanted item in your hand.");
            return true;
        }
        int level = item.getEnchantmentLevel(enchantment);
        int cost = Math.max(0, getConfig().getInt("levels", 3)) * level;
        ItemStack book = new ItemStack(Material.BOOK);
        if (!player.getInventory().containsAtLeast(book, 1)) {
            player.sendMessage(ChatColor.RED + "You need an empty book.");
        } else if (player.getLevel() < cost && player.getGameMode() != GameMode.CREATIVE) {
            player.sendMessage(ChatColor.RED + "You need " + cost + " levels.");
        } else {
            player.getInventory().removeItem(book);
            if (player.getGameMode() != GameMode.CREATIVE) {
                player.setLevel(player.getLevel() - cost);
            }
            item.removeEnchantment(enchantment);
            player.getInventory().setItemInMainHand(item);
            ItemStack result = new ItemStack(Material.ENCHANTED_BOOK);
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta) result.getItemMeta();
            meta.addStoredEnchant(enchantment, level, true);
            result.setItemMeta(meta);
            for (ItemStack rest : player.getInventory().addItem(result).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
            player.sendMessage(ChatColor.GREEN + "Moved onto the book: "
                    + enchantment.getKey().getKey().replace('_', ' ') + " " + level);
        }
        return true;
    }
}
