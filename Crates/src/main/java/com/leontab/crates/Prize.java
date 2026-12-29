package com.leontab.crates;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;

record Prize(ItemStack item, int weight) {

    /** Reads a line such as "DIAMOND 2 10". Returns null if it is wrong. */
    static Prize parse(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (parts.length != 3 || material == null || material.isAir() || !material.isItem()) {
            return null;
        }
        try {
            int amount = Integer.parseInt(parts[1]);
            int weight = Integer.parseInt(parts[2]);
            return amount < 1 || amount > material.getMaxStackSize() || weight < 1 || weight > 1_000_000 ? null
                    : new Prize(new ItemStack(material, amount), weight);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The number is at least 0 and less than the sum of all weights. */
    static Prize pick(List<Prize> prizes, int number) {
        int left = number;
        for (Prize prize : prizes) {
            left -= prize.weight();
            if (left < 0) {
                return prize;
            }
        }
        throw new IllegalArgumentException("The number is too high: " + number);
    }

    static int sumOf(List<Prize> prizes) {
        return prizes.stream().mapToInt(Prize::weight).sum();
    }

    @Override
    public String toString() {
        return item.getAmount() + "x " + item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
