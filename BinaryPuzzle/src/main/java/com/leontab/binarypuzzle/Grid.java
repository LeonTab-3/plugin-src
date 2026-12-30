package com.leontab.binarypuzzle;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Grid extends Menu {

    static final int SIZE = 6;
    private static final int LEFT = 1; // The first column of the grid in the menu
    private static final Material[] COLORS = {Material.WHITE_STAINED_GLASS_PANE, Material.BLUE_WOOL,
            Material.ORANGE_WOOL};

    final int[] fields; // 0 is empty, 1 and 2 are the colors
    final boolean[] given = new boolean[SIZE * SIZE];

    Grid() {
        super(SIZE, "Fill the grid");
        fields = new int[SIZE * SIZE];
        fill(0);
        List<Integer> order = new ArrayList<>(IntStream.range(0, fields.length).boxed().toList());
        Collections.shuffle(order);
        // Takes numbers away as long as only one solution is left
        for (int field : order) {
            int color = fields[field];
            fields[field] = 0;
            if (solutions(0, 2) != 1) {
                fields[field] = color;
                given[field] = true;
            }
        }
        draw();
    }

    static int slot(int field) {
        return field / SIZE * 9 + field % SIZE + LEFT;
    }

    private boolean fill(int field) {
        if (field == fields.length) {
            return true;
        }
        int first = ThreadLocalRandom.current().nextInt(2) + 1;
        for (int color : new int[]{first, 3 - first}) {
            fields[field] = color;
            if (isAllowed(field) && fill(field + 1)) {
                return true;
            }
        }
        fields[field] = 0;
        return false;
    }

    /** Counts the solutions, but not further than the limit. */
    private int solutions(int start, int limit) {
        int field = start;
        while (field < fields.length && fields[field] != 0) {
            field++;
        }
        if (field == fields.length) {
            return 1;
        }
        int found = 0;
        for (int color = 1; color <= 2 && found < limit; color++) {
            fields[field] = color;
            if (isAllowed(field)) {
                found += solutions(field + 1, limit - found);
            }
        }
        fields[field] = 0;
        return found;
    }

    /** Whether the row and the column of the field have no mistake yet. */
    boolean isAllowed(int field) {
        return isLineAllowed(field / SIZE * SIZE, 1) && isLineAllowed(field % SIZE, SIZE);
    }

    private boolean isLineAllowed(int start, int step) {
        int[] counts = new int[3];
        int run = 0;
        int last = 0;
        for (int i = 0; i < SIZE; i++) {
            int color = fields[start + i * step];
            counts[color]++;
            run = color == last ? run + 1 : 1;
            last = color;
            if (color != 0 && (run == 3 || counts[color] > SIZE / 2)) {
                return false;
            }
        }
        return true;
    }

    private boolean isSolved() {
        for (int field = 0; field < fields.length; field++) {
            if (fields[field] == 0 || !isAllowed(field)) {
                return false;
            }
        }
        return true;
    }

    private void draw() {
        for (int field = 0; field < fields.length; field++) {
            Material material = COLORS[fields[field]];
            if (given[field]) {
                material = fields[field] == 1 ? Material.BLUE_CONCRETE : Material.ORANGE_CONCRETE;
            }
            set(slot(field), material, given[field] ? "Fixed" : "Click to change it");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int column = slot % 9 - LEFT;
        int field = slot / 9 * SIZE + column;
        if (column < 0 || column >= SIZE || given[field] || isSolved()) {
            return;
        }
        fields[field] = (fields[field] + 1) % 3;
        draw();
        if (isSolved()) {
            player.sendMessage(ChatColor.GREEN + "Solved! Every line is right.");
        }
    }
}
