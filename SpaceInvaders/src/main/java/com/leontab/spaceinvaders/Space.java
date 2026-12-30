package com.leontab.spaceinvaders;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;

class Space extends Menu {

    private static final int WIDTH = 9;
    private static final int GROUND = 5; // The row of the ship

    final Set<Integer> aliens = new HashSet<>(); // Their slots
    int ship = 4;
    int points;
    boolean finished;
    private final Record record;
    private final BukkitTask task;
    private Player player;
    private int way = 1;
    private int wave;
    private int ticks;
    private int loadedAt; // The laser can shoot again from this tick on

    Space(JavaPlugin plugin, Record record) {
        super(GROUND + 1, "Shoot the aliens");
        this.record = record;
        nextWave();
        draw();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 1, 1);
    }

    @Override
    void open(Player who) {
        player = who;
        super.open(who);
    }

    private void nextWave() {
        wave++;
        for (int row = 0; row < 2; row++) {
            for (int x = 1; x < 7; x++) {
                aliens.add(row * WIDTH + x);
            }
        }
    }

    private void draw() {
        getInventory().clear();
        for (int alien : aliens) {
            set(alien, Material.CREEPER_HEAD, "Alien");
        }
        set(GROUND * WIDTH + ship, finished ? Material.FIRE_CHARGE : Material.IRON_INGOT, "Wave " + wave,
                points + " points");
    }

    private void tick() {
        ticks++;
        if (ticks % Math.max(4, 22 - wave * 2) == 0) {
            march();
        }
    }

    /** To the side, or down and back at the edge. */
    void march() {
        int next = way;
        if (aliens.stream().anyMatch(alien -> alien % WIDTH + way < 0 || alien % WIDTH + way >= WIDTH)) {
            next = WIDTH;
            way = -way;
        }
        Set<Integer> moved = new HashSet<>();
        for (int alien : aliens) {
            moved.add(alien + next);
        }
        aliens.clear();
        aliens.addAll(moved);
        if (aliens.stream().anyMatch(alien -> alien >= GROUND * WIDTH)) {
            aliens.removeIf(alien -> alien >= GROUND * WIDTH);
            finish();
            player.sendMessage(ChatColor.RED + "The aliens have landed! You have " + points + " points.");
            if (points > 0) {
                record.add(player, points);
            }
        }
        draw();
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        if (finished) {
            return;
        }
        ship = slot % WIDTH;
        if (ticks >= loadedAt) {
            loadedAt = ticks + 6;
            who.playSound(who.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 0.3f, 2);
            for (int row = GROUND - 1; row >= 0; row--) {
                if (aliens.remove(row * WIDTH + ship)) {
                    points++;
                    break;
                }
            }
            if (aliens.isEmpty()) {
                nextWave();
            }
        }
        draw();
    }

    private void finish() {
        finished = true;
        task.cancel();
    }

    @Override
    void close(Player who) {
        if (!finished) {
            finish();
        }
    }
}
