package com.leontab.floodit;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Flood extends Menu {

    private static final int WIDTH = 9;
    private static final int HEIGHT = 6;
    private static final Material[] COLORS = {Material.RED_CONCRETE, Material.BLUE_CONCRETE, Material.LIME_CONCRETE,
            Material.YELLOW_CONCRETE, Material.PURPLE_CONCRETE};

    int[] fields = ThreadLocalRandom.current().ints(WIDTH * HEIGHT, 0, COLORS.length).toArray();
    private final Record record;
    private int moves;

    Flood(Record record) {
        super(HEIGHT, "Fill everything with one color");
        this.record = record;
        draw();
    }

    private void draw() {
        for (int field = 0; field < fields.length; field++) {
            set(field, COLORS[fields[field]], "Moves: " + moves);
        }
    }

    boolean isFinished() {
        return IntStream.of(fields).allMatch(color -> color == fields[0]);
    }

    void flood(int color) {
        int old = fields[0];
        if (old == color) {
            return;
        }
        Deque<Integer> queue = new ArrayDeque<>(List.of(0));
        while (!queue.isEmpty()) {
            int field = queue.removeFirst();
            if (fields[field] != old) {
                continue;
            }
            fields[field] = color;
            int x = field % WIDTH;
            if (x > 0) {
                queue.add(field - 1);
            }
            if (x < WIDTH - 1) {
                queue.add(field + 1);
            }
            if (field >= WIDTH) {
                queue.add(field - WIDTH);
            }
            if (field < fields.length - WIDTH) {
                queue.add(field + WIDTH);
            }
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (isFinished() || fields[slot] == fields[0]) {
            return;
        }
        flood(fields[slot]);
        moves++;
        draw();
        if (isFinished()) {
            player.sendMessage(ChatColor.GREEN + "Everything has one color after " + moves + " moves!");
            record.add(player, moves);
        }
    }
}
