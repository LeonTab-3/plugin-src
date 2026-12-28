package org.example.dungeon.listeners;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.example.dungeon.DungeonPlugin;

public class DungeonCountdown {
    private final DungeonPlugin plugin;
    private BukkitTask task;
    private int timeLeft;

    public DungeonCountdown(DungeonPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * @return false if the countdown is already running
     */
    public boolean start() {
        if (task != null) {
            return false;
        }
        timeLeft = plugin.getConfig().getInt("dungeon.lobby_time", 300); // default 5 mins
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 0L, 20L); // runs every second
        return true;
    }

    /**
     * @return false if no countdown is running
     */
    public boolean forceStart(String starterName) {
        if (task == null) {
            return false;
        }
        stop();
        String message = plugin.getConfig().getString("messages.forcestarted", "&8[&cDungeon&8] &aDungeon has been forcibly started by %player%!");
        broadcastMessage(message.replace("%player%", starterName));
        playSoundToAll(Sound.BLOCK_NOTE_BLOCK_BASS, 1);
        return true;
    }

    private void tick() {
        if (timeLeft <= 0) {
            stop();
            broadcastMessage("&8[&cDungeon&8] &aDungeon has started!");
            playSoundToAll(Sound.BLOCK_NOTE_BLOCK_BASS, 1);
            return;
        }

        if (timeLeft % 60 == 0 || timeLeft == 30 || timeLeft <= 5) { // Messages at milestones
            String time = timeLeft % 60 == 0 ? timeLeft / 60 + "m" : timeLeft + "s";
            broadcastMessage("&8[&cDungeon&8] &aDungeon is starting in &7&n" + time + "&a!");
            playSoundToAll(Sound.BLOCK_NOTE_BLOCK_HAT, 2);
        }
        timeLeft--;
    }

    private void stop() {
        task.cancel();
        task = null;
    }

    private void broadcastMessage(String message) {
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
    }

    private void playSoundToAll(Sound sound, float pitch) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.playSound(player.getLocation(), sound, 0.5f, pitch);
        }
    }
}
