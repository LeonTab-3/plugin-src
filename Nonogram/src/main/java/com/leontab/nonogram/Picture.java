package com.leontab.nonogram;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.ThreadLocalRandom;

class Picture extends Menu {

    static final int SIZE = 5;

    final boolean[] filled = new boolean[SIZE * SIZE];
    private final boolean[] marked = new boolean[SIZE * SIZE];
    private final String[] wanted; // The numbers of all rows and then of all columns
    private boolean solved;

    Picture() {
        super(SIZE + 1, "Find the picture");
        boolean[] secret = new boolean[SIZE * SIZE];
        do {
            for (int i = 0; i < secret.length; i++) {
                secret[i] = ThreadLocalRandom.current().nextInt(100) < 60;
            }
        } while (List.of(wanted(secret)).contains("0"));
        wanted = wanted(secret);
        draw();
    }

    static String[] wanted(boolean[] picture) {
        String[] numbers = new String[SIZE * 2];
        for (int i = 0; i < SIZE; i++) {
            numbers[i] = groups(picture, i * SIZE, 1);
            numbers[SIZE + i] = groups(picture, i, SIZE);
        }
        return numbers;
    }

    private static String groups(boolean[] picture, int start, int step) {
        StringJoiner groups = new StringJoiner(" ").setEmptyValue("0");
        int length = 0;
        for (int i = 0; i <= SIZE; i++) {
            if (i < SIZE && picture[start + i * step]) {
                length++;
            } else if (length > 0) {
                groups.add(String.valueOf(length));
                length = 0;
            }
        }
        return groups.toString();
    }

    static int slot(int field) {
        return (field / SIZE + 1) * 9 + field % SIZE + 3;
    }

    private void draw() {
        String[] now = wanted(filled);
        for (int i = 0; i < SIZE; i++) {
            drawNumbers((i + 1) * 9 + 2, i, now);
            drawNumbers(i + 3, SIZE + i, now);
        }
        for (int field = 0; field < filled.length; field++) {
            set(slot(field), filled[field] ? Material.BLACK_CONCRETE
                    : marked[field] ? Material.RED_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE, " ");
        }
    }

    private void drawNumbers(int slot, int line, String[] now) {
        boolean isRight = now[line].equals(wanted[line]);
        set(slot, isRight ? Material.LIME_DYE : Material.PAPER, wanted[line]);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 3;
        int y = slot / 9 - 1;
        if (solved || x < 0 || x >= SIZE || y < 0) {
            return;
        }
        int field = y * SIZE + x;
        if (isRight) {
            marked[field] ^= true;
            filled[field] = false;
        } else {
            filled[field] ^= true;
        }
        draw();
        // Some pictures have the same numbers, and every one of them is right
        if (Arrays.equals(wanted(filled), wanted)) {
            solved = true;
            player.sendMessage(ChatColor.GREEN + "You found the picture!");
        }
    }
}
