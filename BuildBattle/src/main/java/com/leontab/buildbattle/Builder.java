package com.leontab.buildbattle;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** One player with their plot and the points of the others. */
class Builder {

    final Player player;
    final Plot plot;
    final Map<UUID, Integer> votes = new HashMap<>();
    boolean left;

    Builder(Player player, Plot plot) {
        this.player = player;
        this.plot = plot;
    }

    int points() {
        return votes.values().stream().mapToInt(Integer::intValue).sum();
    }
}
