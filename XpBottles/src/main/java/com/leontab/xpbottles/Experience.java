package com.leontab.xpbottles;

import org.bukkit.entity.Player;

/** Converts between levels and points. Every level needs more points than the one before. */
final class Experience {

    private Experience() {
    }

    /** How many points it takes to get from level 0 to this level. */
    static int pointsAt(int level) {
        if (level <= 16) {
            return level * level + 6 * level;
        }
        if (level <= 31) {
            return (int) (2.5 * level * level - 40.5 * level + 360);
        }
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    // Player.getTotalExperience is wrong after enchanting something, so it is calculated here
    static int pointsOf(Player player) {
        return pointsAt(player.getLevel()) + Math.round(player.getExp() * player.getExpToLevel());
    }

    static void setPoints(Player player, int points) {
        int level = 0;
        while (pointsAt(level + 1) <= points) {
            level++;
        }
        int rest = points - pointsAt(level);
        player.setLevel(level);
        player.setExp((float) rest / (pointsAt(level + 1) - pointsAt(level)));
    }
}
