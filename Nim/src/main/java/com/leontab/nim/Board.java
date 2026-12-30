package com.leontab.nim;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.stream.IntStream;

class Board extends Versus {

    final int[] sticks = {1, 3, 5, 7};

    Board(Player one, Player two) {
        super(4, "Nim", one, two,
                "Click a stick. It disappears with all sticks right of it. Do not take the last one!");
        draw();
    }

    private void draw() {
        for (int slot = 0; slot < sticks.length * 9; slot++) {
            if (slot % 9 < sticks[slot / 9]) {
                set(slot, Material.STICK, "Take " + (sticks[slot / 9] - slot % 9));
            } else {
                getInventory().setItem(slot, null);
            }
        }
    }

    @Override
    void move(int slot) {
        int row = slot / 9;
        if (slot % 9 >= sticks[row]) {
            return;
        }
        sticks[row] = slot % 9;
        draw();
        if (IntStream.of(sticks).sum() == 0) {
            win(1 - turn);
        } else {
            nextTurn();
        }
    }
}
