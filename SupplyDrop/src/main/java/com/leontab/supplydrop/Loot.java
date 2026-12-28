package com.leontab.supplydrop;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

record Loot(Material material, int min, int max, double chance) {

    /** Reads a line such as "DIAMOND 2 6 80". */
    static Loot parse(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 4) {
            throw new IllegalArgumentException("expected: item, smallest amount, largest amount, chance");
        }
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || material.isAir() || !material.isItem()) {
            throw new IllegalArgumentException("unknown item " + parts[0]);
        }
        int min = Integer.parseInt(parts[1]);
        int max = Integer.parseInt(parts[2]);
        if (min < 1 || max < min || max > material.getMaxStackSize()) {
            throw new IllegalArgumentException("amounts must be between 1 and " + material.getMaxStackSize());
        }
        double chance = Double.parseDouble(parts[3]);
        // Written this way round so that NaN is rejected too
        if (!(chance > 0 && chance <= 100)) {
            throw new IllegalArgumentException("the chance must be above 0 and at most 100");
        }
        return new Loot(material, min, max, chance);
    }

    /** Returns null when the item is not part of this drop. */
    ItemStack roll(Random random) {
        if (random.nextDouble() * 100 >= chance) {
            return null;
        }
        return new ItemStack(material, min + random.nextInt(max - min + 1));
    }
}
