package com.leontab.reactiontest;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.ThreadLocalRandom;

class Lights extends Menu {

    private final JavaPlugin plugin;
    private final Record record;
    private BukkitTask task;
    private long greenSince;

    Lights(JavaPlugin plugin, Player player, Record record) {
        super(3, "Wait for green, then click");
        this.plugin = plugin;
        this.record = record;
        restart(player);
    }

    private void fill(Material material, String text) {
        for (int slot = 0; slot < 27; slot++) {
            set(slot, material, text);
        }
    }

    private void restart(Player player) {
        greenSince = 0;
        fill(Material.RED_CONCRETE, "Wait...");
        task = plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            greenSince = System.currentTimeMillis();
            fill(Material.LIME_CONCRETE, "Now!");
            task = null;
        }, ThreadLocalRandom.current().nextInt(40, 140));
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (greenSince > 0) {
            // The way to the server and back is not the fault of the player
            int millis = (int) Math.max(1, System.currentTimeMillis() - greenSince - player.getPing());
            player.sendMessage(ChatColor.GREEN + "Your time: " + millis + " milliseconds");
            record.add(player, millis);
            greenSince = 0;
            fill(Material.YELLOW_CONCRETE, "Click to try again");
        } else if (task == null) {
            restart(player);
        } else {
            task.cancel();
            task = null;
            fill(Material.YELLOW_CONCRETE, "Click to try again");
            player.sendMessage(ChatColor.RED + "Too early!");
        }
    }

    @Override
    void close(Player player) {
        if (task != null) {
            task.cancel();
        }
    }
}
