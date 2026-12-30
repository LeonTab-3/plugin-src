package com.leontab.minesweeper;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.stream.IntStream;

class Field extends Menu {

    private static final int WIDTH = 9;
    private static final int HEIGHT = 6;

    final boolean[] mines = new boolean[WIDTH * HEIGHT];
    private final boolean[] opened = new boolean[WIDTH * HEIGHT];
    private final boolean[] flags = new boolean[WIDTH * HEIGHT];
    private final int mineCount;
    private final Record record;
    private long start;
    private boolean finished;

    Field(int mineCount, Record record) {
        super(HEIGHT, "Minesweeper: " + mineCount + " mines");
        this.mineCount = mineCount;
        this.record = record;
        for (int slot = 0; slot < mines.length; slot++) {
            draw(slot);
        }
    }

    private void draw(int slot) {
        if (opened[slot]) {
            int number = countMines(slot);
            if (mines[slot]) {
                set(slot, Material.TNT, "Boom!");
            } else if (number == 0) {
                getInventory().setItem(slot, null);
            } else {
                set(slot, Material.PAPER, number + (number == 1 ? " mine" : " mines") + " around");
                getInventory().getItem(slot).setAmount(number);
            }
        } else {
            set(slot, flags[slot] ? Material.RED_BANNER : Material.GRAY_STAINED_GLASS_PANE, flags[slot] ? "Flag" : "?");
        }
    }

    private static List<Integer> around(int slot) {
        List<Integer> slots = new ArrayList<>();
        for (int x = Math.max(0, slot % WIDTH - 1); x <= Math.min(WIDTH - 1, slot % WIDTH + 1); x++) {
            for (int y = Math.max(0, slot / WIDTH - 1); y <= Math.min(HEIGHT - 1, slot / WIDTH + 1); y++) {
                if (y * WIDTH + x != slot) {
                    slots.add(y * WIDTH + x);
                }
            }
        }
        return slots;
    }

    private int countMines(int slot) {
        return (int) around(slot).stream().filter(other -> mines[other]).count();
    }

    private void placeMines(int first) {
        List<Integer> slots = new ArrayList<>(IntStream.range(0, mines.length).filter(slot -> slot != first).boxed()
                .toList());
        Collections.shuffle(slots);
        slots.subList(0, mineCount).forEach(slot -> mines[slot] = true);
        start = System.currentTimeMillis();
    }

    /** Opens a field, and everything around it when there is no mine near. */
    private void openAll(int first) {
        Deque<Integer> queue = new ArrayDeque<>(List.of(first));
        while (!queue.isEmpty()) {
            int slot = queue.removeFirst();
            if (!opened[slot] && !flags[slot]) {
                opened[slot] = true;
                draw(slot);
                if (countMines(slot) == 0) {
                    queue.addAll(around(slot));
                }
            }
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (finished || opened[slot]) {
            return;
        }
        if (isRight) {
            flags[slot] = !flags[slot];
            draw(slot);
            return;
        }
        if (flags[slot]) {
            return;
        }
        if (start == 0) {
            placeMines(slot);
        }
        if (mines[slot]) {
            finished = true;
            for (int i = 0; i < mines.length; i++) {
                opened[i] |= mines[i];
                draw(i);
            }
            player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
            player.sendMessage(ChatColor.RED + "That was a mine.");
            return;
        }
        openAll(slot);
        if (IntStream.range(0, mines.length).allMatch(i -> opened[i] || mines[i])) {
            finished = true;
            int seconds = (int) ((System.currentTimeMillis() - start) / 1000) + 1;
            player.sendMessage(ChatColor.GREEN + "You found all mines in " + seconds + " seconds!");
            record.add(player, seconds);
        }
    }
}
