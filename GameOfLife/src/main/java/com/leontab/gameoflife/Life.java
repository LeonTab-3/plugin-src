package com.leontab.gameoflife;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Life extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 5;
    private static final int STEP = 45;
    private static final int MANY_STEPS = 46;
    private static final int RANDOM = 52;
    private static final int CLEAR = 53;

    Set<Integer> cells = new HashSet<>();
    private int generation;

    Life() {
        super(HEIGHT + 1, "Game of Life");
        draw();
    }

    private void draw() {
        getInventory().clear();
        for (int slot = 0; slot < WIDTH * HEIGHT; slot++) {
            boolean lives = cells.contains(slot);
            set(slot, lives ? Material.LIME_CONCRETE : Material.GRAY_STAINED_GLASS_PANE, lives ? "Alive" : "Empty");
        }
        set(STEP, Material.ARROW, "One step");
        set(MANY_STEPS, Material.SPECTRAL_ARROW, "Ten steps");
        set(49, Material.CLOCK, "Generation " + generation, cells.size() + " cells");
        set(RANDOM, Material.ENDER_PEARL, "Random cells");
        set(CLEAR, Material.BARRIER, "Clear");
    }

    static Set<Integer> next(Set<Integer> cells) {
        Map<Integer, Integer> neighbors = new HashMap<>();
        for (int cell : cells) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) {
                        int x = Math.floorMod(cell % WIDTH + dx, WIDTH);
                        int y = Math.floorMod(cell / WIDTH + dy, HEIGHT);
                        neighbors.merge(y * WIDTH + x, 1, Integer::sum);
                    }
                }
            }
        }
        Set<Integer> next = new HashSet<>();
        neighbors.forEach((cell, count) -> {
            if (count == 3 || count == 2 && cells.contains(cell)) {
                next.add(cell);
            }
        });
        return next;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot < WIDTH * HEIGHT) {
            if (!cells.remove(slot)) {
                cells.add(slot);
            }
        } else if (slot == STEP || slot == MANY_STEPS) {
            for (int i = 0; i < (slot == STEP ? 1 : 10); i++) {
                cells = next(cells);
                generation++;
            }
        } else if (slot == RANDOM || slot == CLEAR) {
            cells = new HashSet<>();
            generation = 0;
            for (int cell = 0; slot == RANDOM && cell < WIDTH * HEIGHT; cell++) {
                if (ThreadLocalRandom.current().nextInt(3) == 0) {
                    cells.add(cell);
                }
            }
        }
        draw();
    }
}
