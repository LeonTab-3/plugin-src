package com.leontab.threemorris;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.stream.IntStream;

class Board extends Versus {

    private static final int LEFT = 3; // The first column of the board in the menu
    private static final int[][] LINES = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8},
            {2, 4, 6}};

    private final int[] fields = new int[9]; // 0 is empty, otherwise the player + 1
    private int moves;
    private int chosen = -1;

    Board(Player one, Player two) {
        super(3, "Three men's morris", one, two,
                "Put three stones on the board. After that, click one of your stones and a free field to move it.");
        draw();
    }

    static int slot(int field) {
        return field / 3 * 9 + field % 3 + LEFT;
    }

    private void draw() {
        for (int field = 0; field < fields.length; field++) {
            if (fields[field] == 0) {
                set(slot(field), Material.WHITE_STAINED_GLASS_PANE, " ");
            } else {
                set(slot(field), field == chosen ? Material.LIME_CONCRETE : fields[field] == 1 ? Material.BLUE_CONCRETE
                        : Material.RED_CONCRETE, players[fields[field] - 1].getName());
            }
        }
    }

    @Override
    void move(int slot) {
        int column = slot % 9 - LEFT;
        if (column < 0 || column > 2) {
            return;
        }
        int field = slot / 9 * 3 + column;
        boolean isMoving = moves >= 6;
        if (isMoving && fields[field] == turn + 1) {
            chosen = field;
            draw();
            return;
        }
        if (fields[field] != 0 || isMoving && chosen < 0) {
            return;
        }
        if (isMoving) {
            fields[chosen] = 0;
            chosen = -1;
        }
        fields[field] = turn + 1;
        moves++;
        draw();
        for (int[] line : LINES) {
            if (IntStream.of(line).allMatch(part -> fields[part] == turn + 1)) {
                win(turn);
                return;
            }
        }
        nextTurn();
    }
}
