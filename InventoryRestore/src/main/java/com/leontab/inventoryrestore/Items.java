package com.leontab.inventoryrestore;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/** Small helpers for items. */
final class Items {

    private Items() {
    }

    /** Reads an item such as "DIAMOND 3" from the config.yml. Returns null and warns if it is wrong. */
    static ItemStack parse(JavaPlugin plugin, String text) {
        String[] parts = String.valueOf(text).trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException e) {
            // Handled below
        }
        plugin.getLogger().warning("The item \"" + text + "\" in the config.yml is wrong.");
        return null;
    }

    /** Gives an item. What does not fit falls on the ground. */
    static void give(Player player, ItemStack item) {
        for (ItemStack rest : player.getInventory().addItem(item.clone()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    static ItemStack named(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(List.of(lore));
        item.setItemMeta(meta);
        return item;
    }
}
