package com.leontab.safeitems;

import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class SafeItemsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean fits(String pattern, String name) {
        if (pattern.startsWith("*")) {
            return name.endsWith(pattern.substring(1));
        }
        return pattern.endsWith("*") ? name.startsWith(pattern.substring(0, pattern.length() - 1))
                : name.equals(pattern);
    }

    boolean isSafe(ItemStack item) {
        String name = item.getType().name();
        return !item.getEnchantments().isEmpty() && getConfig().getBoolean("enchanted", true)
                || getConfig().getStringList("items").stream()
                .anyMatch(pattern -> fits(pattern.toUpperCase(Locale.ROOT), name));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(ItemSpawnEvent event) {
        protect(event.getEntity());
    }

    private void protect(Item item) {
        if (isSafe(item.getItemStack())) {
            item.setInvulnerable(true);
            if (getConfig().getBoolean("stay-forever")) {
                item.setUnlimitedLifetime(true);
            }
        }
    }
}
