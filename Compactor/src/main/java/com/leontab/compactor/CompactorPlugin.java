package com.leontab.compactor;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Map;

public class CompactorPlugin extends JavaPlugin {

    // Only recipes that also work backwards, so nobody loses anything. Nuggets come first, because
    // the ingots made of them can become blocks right away.
    private static final Map<Material, Material> RECIPES = new LinkedHashMap<>();
    private static final int NEEDED = 9;

    static {
        RECIPES.put(Material.IRON_NUGGET, Material.IRON_INGOT);
        RECIPES.put(Material.GOLD_NUGGET, Material.GOLD_INGOT);
        RECIPES.put(Material.IRON_INGOT, Material.IRON_BLOCK);
        RECIPES.put(Material.GOLD_INGOT, Material.GOLD_BLOCK);
        RECIPES.put(Material.COPPER_INGOT, Material.COPPER_BLOCK);
        RECIPES.put(Material.NETHERITE_INGOT, Material.NETHERITE_BLOCK);
        RECIPES.put(Material.RAW_IRON, Material.RAW_IRON_BLOCK);
        RECIPES.put(Material.RAW_GOLD, Material.RAW_GOLD_BLOCK);
        RECIPES.put(Material.RAW_COPPER, Material.RAW_COPPER_BLOCK);
        RECIPES.put(Material.COAL, Material.COAL_BLOCK);
        RECIPES.put(Material.REDSTONE, Material.REDSTONE_BLOCK);
        RECIPES.put(Material.LAPIS_LAZULI, Material.LAPIS_BLOCK);
        RECIPES.put(Material.DIAMOND, Material.DIAMOND_BLOCK);
        RECIPES.put(Material.EMERALD, Material.EMERALD_BLOCK);
        RECIPES.put(Material.WHEAT, Material.HAY_BLOCK);
        RECIPES.put(Material.SLIME_BALL, Material.SLIME_BLOCK);
        RECIPES.put(Material.DRIED_KELP, Material.DRIED_KELP_BLOCK);
        RECIPES.put(Material.BONE_MEAL, Material.BONE_BLOCK);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have an inventory.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        int used = 0;
        for (Map.Entry<Material, Material> recipe : RECIPES.entrySet()) {
            // Items with a name or other special data are not similar, so they stay
            ItemStack plain = new ItemStack(recipe.getKey());
            int count = 0;
            for (ItemStack item : player.getInventory().getStorageContents()) {
                count += plain.isSimilar(item) ? item.getAmount() : 0;
            }
            int results = count / NEEDED;
            if (results > 0) {
                used += results * NEEDED;
                replace(player, recipe.getKey(), recipe.getValue(), results);
            }
        }
        player.sendMessage(used == 0 ? ChatColor.RED + "You need at least " + NEEDED + " of something, for example iron."
                : ChatColor.GREEN + "Compacted " + used + " items.");
        return true;
    }

    private static void replace(Player player, Material from, Material to, int results) {
        player.getInventory().removeItem(new ItemStack(from, results * NEEDED));
        int left = results;
        while (left > 0) {
            ItemStack stack = new ItemStack(to, Math.min(left, to.getMaxStackSize()));
            left -= stack.getAmount();
            for (ItemStack rest : player.getInventory().addItem(stack).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }
}
