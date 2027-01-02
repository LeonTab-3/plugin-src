package com.leontab.flappybat;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

class Cave extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 6;
    static final int BAT = 2; // The column of the bat
    private static final int GAP = 3;

    final int[] gaps = new int[WIDTH]; // The first free row of every column, or -1 without a wall
    int height = 2; // The row of the bat
    int passed;
    boolean finished;
    private final Record record;
    private final BukkitTask task;
    private Player player;
    private int ticks;
    private int steps;

    Cave(JavaPlugin plugin, Record record) {
        super(HEIGHT, "Flappy bat");
        this.record = record;
        Arrays.fill(gaps, -1);
        draw();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20, 1);
    }

    @Override
    void open(Player who) {
        player = who;
        super.open(who);
    }

    private void tick() {
        if (++ticks >= Math.max(4, 9 - passed / 5)) {
            ticks = 0;
            step();
        }
    }

    void step() {
        System.arraycopy(gaps, 1, gaps, 0, WIDTH - 1);
        gaps[WIDTH - 1] = steps++ % 4 == 0 ? ThreadLocalRandom.current().nextInt(HEIGHT - GAP + 1) : -1;
        height++;
        if (!check() && gaps[BAT] >= 0) {
            passed++;
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1);
        }
        draw();
    }

    /** Returns true if the bat is in a wall or on the ground. */
    private boolean check() {
        int gap = gaps[BAT];
        if (height < HEIGHT && (gap < 0 || height >= gap && height < gap + GAP)) {
            return false;
        }
        finished = true;
        task.cancel();
        player.sendMessage(ChatColor.RED + "Ouch! " + ChatColor.YELLOW + "You passed " + passed + " walls.");
        if (passed > 0) {
            record.add(player, passed);
        }
        return true;
    }

    private void draw() {
        for (int slot = 0; slot < WIDTH * HEIGHT; slot++) {
            int gap = gaps[slot % WIDTH];
            int row = slot / WIDTH;
            if (gap >= 0 && (row < gap || row >= gap + GAP)) {
                set(slot, Material.COBBLED_DEEPSLATE, "Wall");
            } else {
                getInventory().setItem(slot, null);
            }
        }
        if (height < HEIGHT) {
            set(height * WIDTH + BAT, finished ? Material.REDSTONE : Material.BAT_SPAWN_EGG, "Passed: " + passed);
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        if (!finished) {
            height = Math.max(0, height - 2);
            check();
            draw();
        }
    }

    @Override
    void close(Player who) {
        finished = true;
        task.cancel();
    }
}
