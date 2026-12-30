package com.leontab.advancementrewards;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Takes and gives diamonds, the money of these plugins. */
final class Diamonds {

    private Diamonds() {
    }

    static int count(Player player) {
        int amount = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item != null && item.isSimilar(new ItemStack(Material.DIAMOND))) {
                amount += item.getAmount();
            }
        }
        return amount;
    }

    /** Takes the diamonds, or tells the player that there are not enough and returns false. */
    static boolean take(Player player, int amount) {
        if (count(player) < amount) {
            player.sendMessage(ChatColor.RED + "You need " + amount + " diamonds.");
            return false;
        }
        player.getInventory().removeItem(new ItemStack(Material.DIAMOND, amount));
        return true;
    }

    /** What does not fit falls on the ground. */
    static void give(Player player, int amount) {
        for (int left = amount; left > 0; left -= 64) {
            ItemStack stack = new ItemStack(Material.DIAMOND, Math.min(64, left));
            for (ItemStack rest : player.getInventory().addItem(stack).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }
}
