package com.leontab.duel;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/** One duel, from the countdown to the end. */
class Duel {

    final Player first;
    final Player second;
    final double firstHealth;
    final double secondHealth;
    final Location start;
    int countdown;
    int secondsLeft;

    Duel(Player first, Player second, int countdown, int secondsLeft) {
        this.first = first;
        this.second = second;
        this.firstHealth = first.getHealth();
        this.secondHealth = second.getHealth();
        this.start = first.getLocation().clone();
        this.countdown = countdown;
        this.secondsLeft = secondsLeft;
    }

    boolean hasStarted() {
        return countdown <= 0;
    }

    Player opponentOf(Player player) {
        return player.equals(first) ? second : first;
    }
}
