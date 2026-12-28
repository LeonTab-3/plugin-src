package com.leontab.trails;

import org.bukkit.Material;
import org.bukkit.Particle;

enum Trail {

    FLAMES("Flames", Material.BLAZE_POWDER, Particle.FLAME),
    HEARTS("Hearts", Material.POPPY, Particle.HEART),
    NOTES("Notes", Material.NOTE_BLOCK, Particle.NOTE),
    SOULS("Souls", Material.SOUL_SAND, Particle.SOUL),
    LETTERS("Magic letters", Material.ENCHANTING_TABLE, Particle.ENCHANTMENT_TABLE),
    LAVA("Lava", Material.LAVA_BUCKET, Particle.LAVA),
    CHERRIES("Cherry blossoms", Material.CHERRY_LEAVES, Particle.CHERRY_LEAVES),
    STARS("Stars", Material.END_ROD, Particle.END_ROD);

    final String title;
    final Material icon;
    final Particle particle;

    Trail(String title, Material icon, Particle particle) {
        this.title = title;
        this.icon = icon;
        this.particle = particle;
    }

    static Trail find(String name) {
        for (Trail trail : values()) {
            if (trail.name().equals(name)) {
                return trail;
            }
        }
        return null;
    }
}
