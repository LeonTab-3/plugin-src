package com.leontab.wands;

import org.bukkit.Material;

import java.util.Locale;

enum Wand {

    BLINK("Blink Wand", Material.ENDER_PEARL, "Takes you a few blocks forward"),
    FROST("Frost Wand", Material.BLUE_ICE, "Shoots snow that hurts and slows"),
    HEALING("Healing Wand", Material.GOLDEN_APPLE, "Heals you");

    final String title;
    /** The item on top of the two blaze rods in the recipe. */
    final Material core;
    final String description;

    Wand(String title, Material core, String description) {
        this.title = title;
        this.core = core;
        this.description = description;
    }

    String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
