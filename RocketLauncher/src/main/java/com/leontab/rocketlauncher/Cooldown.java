package com.leontab.rocketlauncher;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Players have to wait before they can use something again. */
class Cooldown {

    private final Map<UUID, Long> until = new HashMap<>();
    private final long millis;

    Cooldown(double seconds) {
        millis = (long) (Math.max(0, seconds) * 1000);
    }

    /** Returns true and starts the time, or tells the player how long to wait. */
    boolean use(Player player) {
        long now = System.currentTimeMillis();
        long left = until.getOrDefault(player.getUniqueId(), 0L) - now;
        if (left > 0) {
            player.sendMessage(ChatColor.RED + "Wait " + (left + 999) / 1000 + " more seconds.");
            return false;
        }
        until.values().removeIf(time -> time <= now);
        until.put(player.getUniqueId(), now + millis);
        return true;
    }
}
