package com.leontab.illegalitems;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class IllegalItemsPlugin extends JavaPlugin implements Listener {

    private static final int CHECK_TICKS = 100;

    private final Set<Material> forbidden = new HashSet<>();
    private int extraLevels;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        extraLevels = Math.max(0, getConfig().getInt("extra-levels", 0));
        for (String name : getConfig().getStringList("remove")) {
            Material material = Material.matchMaterial(name);
            if (material == null) {
                getLogger().warning("The item \"" + name + "\" in the config.yml does not exist.");
            } else {
                forbidden.add(material);
            }
        }
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check),
                CHECK_TICKS, CHECK_TICKS);
    }

    private void check(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.hasPermission("illegalitems.bypass")) {
            return;
        }
        ItemStack[] items = player.getInventory().getContents();
        for (int slot = 0; slot < items.length; slot++) {
            ItemStack item = items[slot];
            if (item == null || item.getType().isAir()) {
                continue;
            }
            String problem = repair(item);
            if (problem != null) {
                player.getInventory().setItem(slot, forbidden.contains(item.getType()) ? null : item);
                report(player.getName() + " had " + item.getType().getKey().getKey() + ": " + problem);
            }
        }
    }

    /** Changes the item and returns what was wrong, or null. */
    String repair(ItemStack item) {
        if (forbidden.contains(item.getType())) {
            return "forbidden item";
        }
        String problem = null;
        // Big stacks of potions or tools come from hacked clients
        if (item.getAmount() > Math.max(1, item.getMaxStackSize())) {
            item.setAmount(item.getMaxStackSize());
            problem = "stack too big";
        }
        for (Map.Entry<Enchantment, Integer> entry : Map.copyOf(item.getEnchantments()).entrySet()) {
            Enchantment enchantment = entry.getKey();
            if (entry.getValue() > enchantment.getMaxLevel() + extraLevels) {
                item.addUnsafeEnchantment(enchantment, enchantment.getMaxLevel());
                problem = enchantment.getKey().getKey() + " " + entry.getValue();
            }
        }
        return problem;
    }

    private void report(String text) {
        getLogger().warning(text);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("illegalitems.alerts")) {
                player.sendMessage(ChatColor.RED + text);
            }
        }
    }
}
