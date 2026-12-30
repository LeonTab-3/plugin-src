package com.leontab.frogger;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.ThreadLocalRandom;

class Road extends Menu {

    private static final int WIDTH = 9;
    private static final int LANES = 4; // Rows 1 to 4, the first and the last row are safe
    private static final Material[] CARS = {Material.RED_CONCRETE, Material.YELLOW_CONCRETE, Material.BLUE_CONCRETE,
            Material.WHITE_CONCRETE};

    final boolean[][] cars = new boolean[LANES][WIDTH];
    int frog = 49;
    int crossings;
    boolean finished;
    private final Record record;
    private final BukkitTask task;
    private Player player;
    private int ticks;

    Road(JavaPlugin plugin, Record record) {
        super(LANES + 2, "Cross the road");
        this.record = record;
        for (boolean[] lane : cars) {
            for (int x = 0; x < WIDTH; x++) {
                lane[x] = x % 3 == 0 && ThreadLocalRandom.current().nextInt(4) > 0;
            }
        }
        draw();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 2, 2);
    }

    @Override
    void open(Player who) {
        player = who;
        super.open(who);
    }

    private void draw() {
        for (int slot = 0; slot < (LANES + 2) * WIDTH; slot++) {
            int row = slot / WIDTH;
            boolean isRoad = row >= 1 && row <= LANES;
            if (slot == frog) {
                set(slot, finished ? Material.REDSTONE : Material.SLIME_BALL, "You", crossings + " crossings");
            } else if (isRoad && cars[row - 1][slot % WIDTH]) {
                set(slot, CARS[row - 1], "Car");
            } else {
                set(slot, isRoad ? Material.GRAY_STAINED_GLASS_PANE : Material.LIME_STAINED_GLASS_PANE, " ");
            }
        }
    }

    private void tick() {
        // One step every second in the beginning, later every fifth of a second
        if (++ticks >= Math.max(2, 10 - crossings)) {
            ticks = 0;
            drive();
        }
    }

    /** Moves all cars by one field. Every second lane goes to the left. */
    void drive() {
        for (int lane = 0; lane < LANES; lane++) {
            boolean[] old = cars[lane].clone();
            for (int x = 0; x < WIDTH; x++) {
                cars[lane][x] = old[(x + (lane % 2 == 0 ? WIDTH - 1 : 1)) % WIDTH];
            }
        }
        check();
        draw();
    }

    private void check() {
        int row = frog / WIDTH;
        if (!finished && row >= 1 && row <= LANES && cars[row - 1][frog % WIDTH]) {
            finished = true;
            task.cancel();
            player.sendMessage(ChatColor.RED + "Splat! You crossed the road " + crossings + " times.");
            if (crossings > 0) {
                record.add(player, crossings);
            }
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        int distance = Math.abs(slot % WIDTH - frog % WIDTH) + Math.abs(slot / WIDTH - frog / WIDTH);
        if (finished || distance != 1) {
            return;
        }
        frog = slot;
        if (frog < WIDTH) {
            crossings++;
            frog += (LANES + 1) * WIDTH;
            who.playSound(who.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        }
        check();
        draw();
    }

    @Override
    void close(Player who) {
        if (!finished) {
            finished = true;
            task.cancel();
        }
    }
}
