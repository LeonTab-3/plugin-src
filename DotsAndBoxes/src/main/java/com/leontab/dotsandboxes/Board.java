package com.leontab.dotsandboxes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

class Board extends Versus {

    private static final int ROWS = 5;

    private final boolean[] lines = new boolean[ROWS * 9];
    private final int[] boxes = new int[2]; // How many every player has

    Board(Player one, Player two) {
        super(ROWS, "Dots and boxes", one, two, "Click a line. Who closes a box gets it and goes on.");
        for (int slot = 0; slot < lines.length; slot++) {
            if (isLine(slot)) {
                set(slot, Material.WHITE_STAINED_GLASS_PANE, "Draw a line");
            } else if (slot / 9 % 2 == 0) {
                set(slot, Material.BLACK_CONCRETE, " ");
            }
        }
    }

    private static boolean isLine(int slot) {
        return (slot / 9 + slot % 9) % 2 == 1;
    }

    @Override
    void move(int slot) {
        if (!isLine(slot) || lines[slot]) {
            return;
        }
        lines[slot] = true;
        set(slot, turn == 0 ? Material.BLUE_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE,
                players[turn].getName());
        int before = boxes[turn];
        // A line lies between two boxes, or at the edge of the board
        if (slot / 9 % 2 == 0) {
            checkBox(slot - 9);
            checkBox(slot + 9);
        } else {
            if (slot % 9 > 0) {
                checkBox(slot - 1);
            }
            if (slot % 9 < 8) {
                checkBox(slot + 1);
            }
        }
        if (boxes[0] + boxes[1] == 8) {
            end(ChatColor.GREEN + (boxes[0] == boxes[1] ? "Nobody wins."
                    : players[boxes[0] > boxes[1] ? 0 : 1].getName() + " wins!") + " " + boxes[0] + " to " + boxes[1]);
        } else if (boxes[turn] == before) {
            nextTurn();
        }
    }

    private void checkBox(int box) {
        if (box > 0 && box < lines.length && lines[box - 9] && lines[box + 9] && lines[box - 1] && lines[box + 1]) {
            boxes[turn]++;
            set(box, turn == 0 ? Material.BLUE_CONCRETE : Material.RED_CONCRETE, players[turn].getName());
        }
    }
}
