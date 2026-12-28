package com.leontab.dailyquests;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

record Quest(Type type, String target, int amount, ItemStack reward) {

    static final String ANY = "ANY";

    enum Type {
        MINE, KILL, FISH
    }

    /** Reads a line such as "KILL ZOMBIE 20 DIAMOND 2". */
    static Quest parse(String line) {
        String[] parts = line.trim().toUpperCase(Locale.ROOT).split("\\s+");
        if (parts.length != 5) {
            throw new IllegalArgumentException("expected: type, what, how many, reward, amount");
        }
        Type type = Type.valueOf(parts[0]);
        if (type == Type.KILL) {
            EntityType.valueOf(parts[1]); // Throws when there is no such mob
        } else if (!parts[1].equals(ANY) && Material.matchMaterial(parts[1]) == null) {
            throw new IllegalArgumentException("unknown block or item " + parts[1]);
        }
        int amount = Integer.parseInt(parts[2]);
        Material reward = Material.matchMaterial(parts[3]);
        int rewardAmount = Integer.parseInt(parts[4]);
        if (reward == null || reward.isAir() || !reward.isItem()) {
            throw new IllegalArgumentException("unknown reward " + parts[3]);
        }
        if (amount < 1 || rewardAmount < 1 || rewardAmount > reward.getMaxStackSize()) {
            throw new IllegalArgumentException("a number is too small or too large");
        }
        return new Quest(type, parts[1], amount, new ItemStack(reward, rewardAmount));
    }

    boolean matches(Type type, String target) {
        return this.type == type && (this.target.equals(ANY) || this.target.equals(target));
    }

    String describe() {
        String what = target.toLowerCase(Locale.ROOT).replace('_', ' ');
        return switch (type) {
            case MINE -> "Mine " + amount + "x " + what;
            case KILL -> "Kill " + amount + "x " + what;
            case FISH -> "Catch " + amount + "x " + (target.equals(ANY) ? "anything" : what);
        };
    }
}
