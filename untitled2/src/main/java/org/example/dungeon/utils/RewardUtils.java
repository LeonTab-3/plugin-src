package org.example.dungeon.utils;

import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public class RewardUtils {
    public static void giveReward(Player player, String item, int amount, int chance) {
        Material material = Material.matchMaterial(item);
        if (material == null) {
            throw new IllegalArgumentException("Unknown item in the rewards: " + item);
        }
        if (ThreadLocalRandom.current().nextInt(100) < chance) {
            // Drop what does not fit into the inventory
            for (ItemStack rest : player.getInventory().addItem(new ItemStack(material, amount)).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }
}
