package com.leontab.recycler;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Map;

public class RecyclerPlugin extends JavaPlugin {

    private static final Map<String, Material> MATERIALS = Map.of(
            "LEATHER", Material.LEATHER, "IRON", Material.IRON_INGOT, "GOLDEN", Material.GOLD_INGOT,
            "DIAMOND", Material.DIAMOND);
    // How many of the material the recipe needs
    private static final Map<String, Integer> COSTS = Map.of(
            "HELMET", 5, "CHESTPLATE", 8, "LEGGINGS", 7, "BOOTS", 4,
            "PICKAXE", 3, "AXE", 3, "SWORD", 2, "HOE", 2, "SHOVEL", 1);

    private double share;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // More than 100 percent would create materials out of nothing
        share = Math.max(0, Math.min(100, getConfig().getDouble("percent", 50))) / 100;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can recycle.");
            return true;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        // For example DIAMOND_SWORD
        String[] name = item.getType().name().split("_");
        Material material = name.length == 2 ? MATERIALS.get(name[0]) : null;
        Integer cost = name.length == 2 ? COSTS.get(name[1]) : null;
        if (material == null || cost == null) {
            player.sendMessage(ChatColor.RED + "Hold a tool or a piece of armor made of leather, iron, gold or diamond.");
            return true;
        }
        if (item.hasItemMeta() && (item.getItemMeta().hasEnchants() || item.getItemMeta().hasDisplayName())) {
            player.sendMessage(ChatColor.RED + "This item is special. Enchanted and named items are not recycled.");
            return true;
        }
        int amount = materialsFor(item, cost);
        if (amount == 0) {
            player.sendMessage(ChatColor.RED + "Nothing would be left of this item.");
            return true;
        }
        player.getInventory().setItemInMainHand(null);
        for (ItemStack rest : player.getInventory().addItem(new ItemStack(material, amount)).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
        player.sendMessage(ChatColor.GREEN + "You got " + amount + "x "
                + material.name().toLowerCase(Locale.ROOT).replace('_', ' ') + " back.");
        return true;
    }

    private int materialsFor(ItemStack item, int cost) {
        int damage = item.getItemMeta() instanceof Damageable meta ? meta.getDamage() : 0;
        double left = 1 - (double) damage / item.getType().getMaxDurability();
        return (int) (cost * share * left);
    }
}
