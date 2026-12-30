package com.leontab.snake;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Game extends Menu {

    private static final int WIDTH = 9;
    private static final int HEIGHT = 6;

    private final JavaPlugin plugin;
    private final Player player;
    private final Record record;
    final Deque<Integer> snake = new ArrayDeque<>(List.of(20, 19)); // The head is first
    int apple;
    private int stepX = 1;
    private int stepY;
    private boolean turned;
    private boolean finished;

    Game(JavaPlugin plugin, Player player, Record record) {
        super(HEIGHT, "Snake");
        this.plugin = plugin;
        this.player = player;
        this.record = record;
        placeApple();
        draw();
        plan();
    }

    private void plan() {
        long ticks = Math.max(3, 10 - snake.size() / 3);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!finished) {
                step();
            }
        }, ticks);
    }

    private void placeApple() {
        List<Integer> free = IntStream.range(0, WIDTH * HEIGHT).filter(slot -> !snake.contains(slot)).boxed().toList();
        apple = free.isEmpty() ? -1 : free.get(ThreadLocalRandom.current().nextInt(free.size()));
    }

    private void draw() {
        getInventory().clear();
        snake.forEach(slot -> set(slot, Material.LIME_CONCRETE, "Snake"));
        set(snake.getFirst(), Material.GREEN_CONCRETE, "Head");
        if (apple >= 0) {
            set(apple, Material.APPLE, "Apple");
        }
    }

    void step() {
        int x = snake.getFirst() % WIDTH + stepX;
        int y = snake.getFirst() / WIDTH + stepY;
        int next = y * WIDTH + x;
        boolean eats = next == apple;
        if (!eats) {
            // The tail moves away first, so the snake can follow it
            snake.removeLast();
        }
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || snake.contains(next)) {
            finish(ChatColor.RED + "Game over! ");
            return;
        }
        snake.addFirst(next);
        turned = false;
        if (eats) {
            player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EAT, 1, 1);
            placeApple();
        }
        draw();
        if (apple < 0) {
            finish(ChatColor.GREEN + "The snake fills everything! ");
        } else {
            plan();
        }
    }

    private void finish(String text) {
        finished = true;
        int length = snake.size();
        player.sendMessage(text + ChatColor.YELLOW + "Your snake was " + length + " long.");
        record.add(player, length);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % WIDTH - snake.getFirst() % WIDTH;
        int y = slot / WIDTH - snake.getFirst() / WIDTH;
        if (turned || x == 0 && y == 0) {
            return;
        }
        // The snake turns left or right, it cannot go back
        if (stepX != 0 && y != 0) {
            stepX = 0;
            stepY = Integer.signum(y);
            turned = true;
        } else if (stepY != 0 && x != 0) {
            stepY = 0;
            stepX = Integer.signum(x);
            turned = true;
        }
    }

    @Override
    void close(Player player) {
        finished = true;
    }
}
