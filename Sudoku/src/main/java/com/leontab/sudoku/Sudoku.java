package com.leontab.sudoku;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

class Sudoku extends Menu {

    static final int SIZE = 6;

    final int[] fields;
    private final boolean[] fixed = new boolean[SIZE * SIZE];
    private final Record record;
    private final long start = System.currentTimeMillis();
    private boolean finished;

    Sudoku(Record record) {
        super(SIZE, "Sudoku");
        this.record = record;
        fields = create();
        for (int field = 0; field < fields.length; field++) {
            fixed[field] = fields[field] > 0;
            draw(field);
        }
    }

    /** Fills all fields and then takes numbers away as long as only one solution is left. */
    static int[] create() {
        int[] fields = new int[SIZE * SIZE];
        fill(fields, 0);
        List<Integer> order = new ArrayList<>(IntStream.range(0, fields.length).boxed().toList());
        Collections.shuffle(order);
        for (int field : order) {
            int number = fields[field];
            fields[field] = 0;
            if (countSolutions(fields, 0) != 1) {
                fields[field] = number;
            }
        }
        return fields;
    }

    private static boolean fill(int[] fields, int field) {
        if (field == fields.length) {
            return true;
        }
        List<Integer> numbers = new ArrayList<>(IntStream.rangeClosed(1, SIZE).boxed().toList());
        Collections.shuffle(numbers);
        for (int number : numbers) {
            if (fits(fields, field, number)) {
                fields[field] = number;
                if (fill(fields, field + 1)) {
                    return true;
                }
                fields[field] = 0;
            }
        }
        return false;
    }

    /** Stops at two, because more are not interesting. */
    static int countSolutions(int[] fields, int start) {
        int field = start;
        while (field < fields.length && fields[field] > 0) {
            field++;
        }
        if (field == fields.length) {
            return 1;
        }
        int count = 0;
        for (int number = 1; number <= SIZE && count < 2; number++) {
            if (fits(fields, field, number)) {
                fields[field] = number;
                count += countSolutions(fields, field + 1);
                fields[field] = 0;
            }
        }
        return count;
    }

    static boolean fits(int[] fields, int field, int number) {
        int x = field % SIZE;
        int y = field / SIZE;
        for (int other = 0; other < fields.length; other++) {
            int otherX = other % SIZE;
            int otherY = other / SIZE;
            boolean related = otherX == x || otherY == y || otherX / 3 == x / 3 && otherY / 2 == y / 2;
            if (other != field && related && fields[other] == number) {
                return false;
            }
        }
        return true;
    }

    private void draw(int field) {
        // Two gray colors show the boxes
        boolean isLight = (field % SIZE / 3 + field / SIZE / 2) % 2 == 0;
        int slot = field / SIZE * 9 + field % SIZE + 1;
        if (fields[field] == 0) {
            set(slot, isLight ? Material.WHITE_STAINED_GLASS_PANE : Material.LIGHT_GRAY_STAINED_GLASS_PANE, "Empty");
        } else {
            set(slot, fixed[field] ? Material.STONE : isLight ? Material.WHITE_WOOL : Material.LIGHT_GRAY_WOOL,
                    String.valueOf(fields[field]));
            getInventory().getItem(slot).setAmount(fields[field]);
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 1;
        int field = slot / 9 * SIZE + x;
        if (finished || x < 0 || x >= SIZE || fixed[field]) {
            return;
        }
        fields[field] = Math.floorMod(fields[field] + (isRight ? -1 : 1), SIZE + 1);
        draw(field);
        if (IntStream.range(0, fields.length).allMatch(i -> fields[i] > 0 && fits(fields, i, fields[i]))) {
            finished = true;
            int seconds = (int) ((System.currentTimeMillis() - start) / 1000) + 1;
            player.sendMessage(ChatColor.GREEN + "Solved in " + seconds + " seconds!");
            record.add(player, seconds);
        }
    }
}
