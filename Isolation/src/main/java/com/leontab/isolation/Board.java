package com.leontab.isolation;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.stream.IntStream;

class Board extends Versus {

    private static final int ROWS = 6;

    final boolean[] broken = new boolean[ROWS * 9];
    final int[] at = {49, 4}; // Where the players stand

    Board(Player one, Player two) {
        super(ROWS, "Isolation", one, two, "Click a field next to you. The field that you leave breaks.");
        draw();
    }

    private void draw() {
        for (int slot = 0; slot < broken.length; slot++) {
            if (slot == at[0] || slot == at[1]) {
                int player = slot == at[0] ? 0 : 1;
                set(slot, player == 0 ? Material.BLUE_CONCRETE : Material.RED_CONCRETE, players[player].getName());
            } else if (broken[slot]) {
                getInventory().setItem(slot, null);
            } else {
                set(slot, Material.WHITE_STAINED_GLASS_PANE, " ");
            }
        }
    }

    private boolean canGo(int player, int slot) {
        int right = Math.abs(slot % 9 - at[player] % 9);
        int down = Math.abs(slot / 9 - at[player] / 9);
        return !broken[slot] && slot != at[0] && slot != at[1] && Math.max(right, down) == 1;
    }

    @Override
    void move(int slot) {
        if (!canGo(turn, slot)) {
            return;
        }
        broken[at[turn]] = true;
        at[turn] = slot;
        draw();
        if (IntStream.range(0, broken.length).noneMatch(field -> canGo(1 - turn, field))) {
            win(turn);
        } else {
            nextTurn();
        }
    }
}
