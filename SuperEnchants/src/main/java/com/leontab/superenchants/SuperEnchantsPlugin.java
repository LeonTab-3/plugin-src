package com.leontab.superenchants;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class SuperEnchantsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns the level when both are combined. */
    static int combine(int one, int two, int usual, int extra) {
        int level = one == two ? one + 1 : Math.max(one, two);
        return Math.min(level, usual == 1 ? 1 : usual + extra);
    }

    private static Map<Enchantment, Integer> enchantsOf(ItemStack item) {
        return item.getItemMeta() instanceof EnchantmentStorageMeta meta ? meta.getStoredEnchants()
                : item.getEnchantments();
    }

    /** Returns the new item, or null if Minecraft does it right on its own. */
    ItemStack result(ItemStack first, ItemStack second) {
        if (first == null || second == null || second.getType() != Material.ENCHANTED_BOOK
                || first.getAmount() != 1 || second.getAmount() != 1) {
            return null;
        }
        int extra = Math.max(0, Math.min(200, getConfig().getInt("extra-levels", 2)));
        Map<Enchantment, Integer> own = enchantsOf(first);
        boolean isBook = first.getType() == Material.ENCHANTED_BOOK;
        boolean isHigh = false;
        ItemStack result = first.clone();
        ItemMeta meta = result.getItemMeta();
        for (Map.Entry<Enchantment, Integer> entry : enchantsOf(second).entrySet()) {
            Enchantment enchantment = entry.getKey();
            boolean fits = isBook || enchantment.canEnchantItem(first);
            boolean conflicts = own.keySet().stream().anyMatch(other -> !other.equals(enchantment)
                    && other.conflictsWith(enchantment));
            if (!fits || conflicts) {
                continue;
            }
            int level = combine(own.getOrDefault(enchantment, 0), entry.getValue(), enchantment.getMaxLevel(), extra);
            isHigh |= level > enchantment.getMaxLevel();
            if (meta instanceof EnchantmentStorageMeta book) {
                book.addStoredEnchant(enchantment, level, true);
            } else {
                meta.addEnchant(enchantment, level, true);
            }
        }
        result.setItemMeta(meta);
        return isHigh ? result : null;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onAnvil(PrepareAnvilEvent event) {
        ItemStack result = result(event.getInventory().getItem(0), event.getInventory().getItem(1));
        if (result != null) {
            event.setResult(result);
            int cost = Math.max(1, Math.min(39, getConfig().getInt("cost", 20)));
            // The anvil calculates its own price after this event
            getServer().getScheduler().runTask(this, () -> event.getInventory().setRepairCost(cost));
        }
    }
}
