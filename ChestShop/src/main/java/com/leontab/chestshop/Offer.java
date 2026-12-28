package com.leontab.chestshop;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/** What a shop sells and what it costs. */
record Offer(ItemStack goods, ItemStack price) {

    static Offer parse(String goods, String price) {
        return new Offer(parseItem(goods), parseItem(price));
    }

    /** Reads a line such as "16 DIRT" or "1 golden apple". */
    private static ItemStack parseItem(String line) {
        String[] parts = line.trim().split("\\s+", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Write an amount and an item, for example 16 DIRT.");
        }
        Material material = Material.matchMaterial(parts[1]);
        if (material == null || material.isAir() || !material.isItem()) {
            throw new IllegalArgumentException("There is no item called " + parts[1] + ".");
        }
        int amount;
        try {
            amount = Integer.parseInt(parts[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(parts[0] + " is not a valid amount.");
        }
        if (amount < 1 || amount > material.getMaxStackSize()) {
            throw new IllegalArgumentException("The amount must be between 1 and " + material.getMaxStackSize() + ".");
        }
        return new ItemStack(material, amount);
    }
}
