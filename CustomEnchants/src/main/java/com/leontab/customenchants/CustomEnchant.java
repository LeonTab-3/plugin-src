package com.leontab.customenchants;

import org.bukkit.Material;

import java.util.Locale;

enum CustomEnchant {

    SMELTING("Smelting", "Ores and stone drop already smelted", "_PICKAXE", "_SHOVEL"),
    TELEKINESIS("Telekinesis", "Mined items go right into your inventory", "_PICKAXE", "_SHOVEL", "_AXE", "_HOE"),
    VAMPIRE("Vampire", "Killing something heals you by one heart", "_SWORD", "_AXE"),
    VENOM("Venom", "Every fifth hit poisons on average", "_SWORD", "_AXE");

    final String title;
    final String description;
    private final String[] tools;

    CustomEnchant(String title, String description, String... tools) {
        this.title = title;
        this.description = description;
        this.tools = tools;
    }

    String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    boolean fits(Material material) {
        for (String tool : tools) {
            if (material.name().endsWith(tool)) {
                return true;
            }
        }
        return false;
    }

    /** Returns the enchantment with this name, or null. */
    static CustomEnchant find(String name) {
        for (CustomEnchant enchant : values()) {
            if (enchant.name().equalsIgnoreCase(name)) {
                return enchant;
            }
        }
        return null;
    }
}
