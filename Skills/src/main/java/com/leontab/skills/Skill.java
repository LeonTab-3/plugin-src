package com.leontab.skills;

import java.util.Locale;

enum Skill {

    MINING("Mining", "double-ore-chance", "chance of double ore"),
    FIGHTING("Fighting", "extra-damage", "more damage"),
    FARMING("Farming", "double-crop-chance", "chance of double harvest");

    final String title;
    /** The name of the setting for the perk. */
    final String setting;
    final String perk;

    Skill(String title, String setting, String perk) {
        this.title = title;
        this.setting = setting;
        this.perk = perk;
    }

    String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Level 1 needs 50 points, level 2 needs 200, level 10 needs 5000. */
    static int pointsFor(int level) {
        return 50 * level * level;
    }

    static int levelFor(int points) {
        return (int) Math.sqrt(points / 50.0);
    }
}
