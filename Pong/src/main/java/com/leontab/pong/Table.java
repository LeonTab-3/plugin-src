package com.leontab.pong;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.ThreadLocalRandom;

class Table extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 6;
    private static final int GOAL = 5;

    final Player[] players;
    final int[] paddles = {2, 2}; // The upper of two fields
    final int[] points = new int[2];
    int x;
    int y;
    int stepX;
    int stepY;
    boolean finished;
    private final BukkitTask task;
    private int ticks;
    private int hits;

    Table(JavaPlugin plugin, Player one, Player two) {
        super(HEIGHT, "Pong");
        players = new Player[]{one, two};
        serve(ThreadLocalRandom.current().nextBoolean() ? 1 : -1);
        draw();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 40, 1);
    }

    private void tick() {
        if (++ticks >= Math.max(2, 7 - hits / 2)) {
            ticks = 0;
            step();
        }
    }

    void serve(int way) {
        x = WIDTH / 2;
        y = ThreadLocalRandom.current().nextInt(1, HEIGHT - 1);
        stepX = way;
        stepY = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
        hits = 0;
    }

    void step() {
        if (y + stepY < 0 || y + stepY >= HEIGHT) {
            stepY = -stepY;
        }
        int nextX = x + stepX;
        int nextY = y + stepY;
        int side = nextX == 0 ? 0 : nextX == WIDTH - 1 ? 1 : -1;
        if (side < 0) {
            x = nextX;
        } else if (nextY == paddles[side] || nextY == paddles[side] + 1) {
            stepX = -stepX;
            stepY = nextY == paddles[side] ? -1 : 1;
            hits++;
            players[side].playSound(players[side].getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
        } else {
            score(1 - side);
            draw();
            return;
        }
        y = nextY;
        draw();
    }

    private void score(int winner) {
        points[winner]++;
        boolean isOver = points[winner] >= GOAL;
        for (Player player : players) {
            player.sendMessage(ChatColor.YELLOW + "" + points[0] + " : " + points[1]);
        }
        if (isOver) {
            end(ChatColor.GREEN + players[winner].getName() + " wins!");
        } else {
            serve(winner == 0 ? 1 : -1);
        }
    }

    private void end(String text) {
        finished = true;
        task.cancel();
        for (Player player : players) {
            player.sendMessage(text);
        }
    }

    private void draw() {
        getInventory().clear();
        for (int side = 0; side < 2; side++) {
            for (int part = 0; part < 2; part++) {
                set((paddles[side] + part) * WIDTH + side * (WIDTH - 1), side == 0 ? Material.RED_CONCRETE
                        : Material.BLUE_CONCRETE, players[side].getName() + ": " + points[side]);
            }
        }
        if (!finished) {
            set(y * WIDTH + x, Material.SNOWBALL, "Ball");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int side = player.equals(players[0]) ? 0 : 1;
        int row = slot / WIDTH;
        if (finished) {
            return;
        }
        if (row < paddles[side]) {
            paddles[side]--;
        } else if (row > paddles[side] + 1) {
            paddles[side]++;
        }
        draw();
    }

    @Override
    void close(Player player) {
        if (!finished) {
            end(ChatColor.RED + player.getName() + " left the game.");
        }
    }
}
