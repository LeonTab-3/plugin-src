package com.leontab.breakout;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

class Wall extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 6;
    static final int ROWS = 2; // Of bricks
    private static final Material[] BRICKS = {Material.RED_CONCRETE, Material.ORANGE_CONCRETE};

    final boolean[][] bricks = new boolean[ROWS][WIDTH];
    int paddle = WIDTH / 2; // The middle of three fields
    int x = WIDTH / 2;
    int y = HEIGHT - 2;
    int stepX = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
    int stepY = -1;
    int broken;
    boolean finished;
    private int level;
    private final Record record;
    private final BukkitTask task;
    private Player player;
    private int ticks;

    Wall(JavaPlugin plugin, Record record) {
        super(HEIGHT, "Breakout");
        this.record = record;
        build();
        draw();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20, 1);
    }

    @Override
    void open(Player who) {
        player = who;
        super.open(who);
    }

    private void build() {
        for (boolean[] row : bricks) {
            Arrays.fill(row, true);
        }
    }

    private void tick() {
        if (++ticks >= Math.max(2, 7 - level)) {
            ticks = 0;
            step();
        }
    }

    void step() {
        if (finished) {
            return;
        }
        if (x + stepX < 0 || x + stepX >= WIDTH) {
            stepX = -stepX;
        }
        if (y + stepY < 0) {
            stepY = 1;
        }
        int nextX = x + stepX;
        int nextY = y + stepY;
        if (nextY < ROWS && bricks[nextY][nextX]) {
            hit(nextX, nextY);
        } else if (nextY < HEIGHT - 1) {
            x = nextX;
            y = nextY;
        } else if (Math.abs(nextX - paddle) <= 1) {
            stepY = -1;
            stepX = nextX == paddle ? stepX : nextX - paddle;
            x = nextX;
        } else {
            lose();
        }
        draw();
    }

    private void hit(int brickX, int brickY) {
        bricks[brickY][brickX] = false;
        stepY = -stepY;
        broken++;
        player.playSound(player.getLocation(), Sound.BLOCK_STONE_BREAK, 1, 1);
        if (broken % (ROWS * WIDTH) == 0) {
            level++;
            build();
            x = paddle;
            y = HEIGHT - 2;
            stepY = -1;
        }
    }

    private void lose() {
        finished = true;
        task.cancel();
        player.sendMessage(ChatColor.RED + "The ball is gone! " + ChatColor.YELLOW + "You broke " + broken
                + " bricks.");
        if (broken > 0) {
            record.add(player, broken);
        }
    }

    private void draw() {
        getInventory().clear();
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < WIDTH; column++) {
                if (bricks[row][column]) {
                    set(row * WIDTH + column, BRICKS[row], "Brick", "Broken: " + broken);
                }
            }
        }
        for (int part = -1; part <= 1; part++) {
            set((HEIGHT - 1) * WIDTH + paddle + part, Material.LIGHT_GRAY_CONCRETE, "Paddle");
        }
        if (!finished) {
            set(y * WIDTH + x, Material.SNOWBALL, "Ball");
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        if (!finished) {
            paddle = Math.max(1, Math.min(WIDTH - 2, slot % WIDTH));
            draw();
        }
    }

    @Override
    void close(Player who) {
        finished = true;
        task.cancel();
    }
}
