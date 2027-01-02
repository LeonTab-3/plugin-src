package com.leontab.domineering;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.stream.IntStream;

class Board extends Versus {

    private static final int SIZE = 6;
    private static final int[] STEPS = {9, 1}; // To the other half of a tile
    private static final Material[] COLORS = {Material.RED_CONCRETE, Material.BLUE_CONCRETE};

    Board(Player one, Player two) {
        super(SIZE, "Domineering", one, two, one.getName() + " lays tiles from top to bottom, " + two.getName()
                + " from left to right.");
        for (int slot = 0; slot < SIZE * 9; slot++) {
            if (slot % 9 >= SIZE) {
                set(slot, Material.GRAY_STAINED_GLASS_PANE, " ");
            }
        }
    }

    private boolean isFree(int slot) {
        return slot >= 0 && slot < SIZE * 9 && getInventory().getItem(slot) == null;
    }

    boolean fits(int player, int slot) {
        return isFree(slot) && isFree(slot + STEPS[player]);
    }

    private boolean canMove(int player) {
        return IntStream.range(0, SIZE * 9).anyMatch(slot -> fits(player, slot));
    }

    @Override
    void move(int slot) {
        if (!fits(turn, slot)) {
            return;
        }
        set(slot, COLORS[turn], players[turn].getName());
        set(slot + STEPS[turn], COLORS[turn], players[turn].getName());
        nextTurn();
        if (!canMove(turn)) {
            win(1 - turn);
        }
    }
}
