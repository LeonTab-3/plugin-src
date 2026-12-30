package com.leontab.samegame;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Field extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 6;
    private static final Material[] COLORS = {null, Material.RED_CONCRETE, Material.YELLOW_CONCRETE,
            Material.LIME_CONCRETE, Material.BLUE_CONCRETE};

    final int[] blocks = new int[WIDTH * HEIGHT]; // 0 is empty
    private final Record record;
    private int points;

    Field(Record record) {
        super(HEIGHT, "Remove the groups");
        this.record = record;
        for (int i = 0; i < blocks.length; i++) {
            blocks[i] = ThreadLocalRandom.current().nextInt(4) + 1;
        }
        draw();
    }

    private void draw() {
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i] == 0) {
                getInventory().setItem(i, null);
            } else {
                set(i, COLORS[blocks[i]], points + " points");
            }
        }
    }

    Set<Integer> group(int start) {
        Set<Integer> group = new HashSet<>(Set.of(start));
        Deque<Integer> open = new ArrayDeque<>(group);
        while (!open.isEmpty()) {
            int block = open.poll();
            for (int[] way : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int x = block % WIDTH + way[0];
                int y = block / WIDTH + way[1];
                if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT && blocks[y * WIDTH + x] == blocks[start]
                        && group.add(y * WIDTH + x)) {
                    open.add(y * WIDTH + x);
                }
            }
        }
        return group;
    }

    /** Lets all blocks fall and moves the columns to the left. */
    private void fall() {
        int column = 0;
        for (int x = 0; x < WIDTH; x++) {
            List<Integer> rest = new ArrayList<>(); // From the bottom to the top
            for (int y = HEIGHT - 1; y >= 0; y--) {
                if (blocks[y * WIDTH + x] != 0) {
                    rest.add(blocks[y * WIDTH + x]);
                }
                blocks[y * WIDTH + x] = 0;
            }
            for (int i = 0; i < rest.size(); i++) {
                blocks[(HEIGHT - 1 - i) * WIDTH + column] = rest.get(i);
            }
            column += rest.isEmpty() ? 0 : 1;
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        Set<Integer> group = blocks[slot] == 0 ? Set.of() : group(slot);
        if (group.size() < 2) {
            return;
        }
        group.forEach(block -> blocks[block] = 0);
        points += group.size() * group.size();
        fall();
        boolean isEmpty = IntStream.of(blocks).allMatch(block -> block == 0);
        points += isEmpty ? 200 : 0;
        draw();
        if (IntStream.range(0, blocks.length).noneMatch(i -> blocks[i] != 0 && group(i).size() > 1)) {
            player.sendMessage(ChatColor.GREEN + (isEmpty ? "The field is empty! " : "No group is left. ")
                    + "You have " + points + " points.");
            record.add(player, points);
        }
    }
}
