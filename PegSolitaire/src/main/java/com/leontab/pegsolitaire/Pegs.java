package com.leontab.pegsolitaire;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

class Pegs extends Menu {

    private static final int ROWS = 5;
    private static final int[][] JUMPS = {{0, 4}, {0, -4}, {2, 2}, {2, -2}, {-2, 2}, {-2, -2}}; // Rows and columns

    final Set<Integer> pegs = new HashSet<>(); // Their slots
    private final Record record;
    private int chosen = -1;

    Pegs(Record record) {
        super(ROWS, "Leave only one peg");
        this.record = record;
        for (int slot = 0; slot < ROWS * 9; slot++) {
            if (isHole(slot)) {
                pegs.add(slot);
            }
        }
        pegs.remove(4); // The one on top
        draw();
    }

    /** The board is a triangle with its tip on top. */
    private static boolean isHole(int slot) {
        int row = slot / 9;
        int fromMiddle = Math.abs(slot % 9 - 4);
        return slot >= 0 && row < ROWS && fromMiddle <= row && (row + fromMiddle) % 2 == 0;
    }

    private void draw() {
        for (int slot = 0; slot < ROWS * 9; slot++) {
            if (isHole(slot)) {
                boolean isPeg = pegs.contains(slot);
                set(slot, slot == chosen ? Material.LIME_CONCRETE : isPeg ? Material.ORANGE_CONCRETE
                        : Material.GRAY_STAINED_GLASS_PANE, isPeg ? "Peg" : "Hole");
            }
        }
    }

    /** Returns the peg that is jumped over, or -1 if this is no jump. */
    private int between(int from, int to) {
        for (int[] jump : JUMPS) {
            int column = from % 9 + jump[1];
            if (column >= 0 && column < 9 && (from / 9 + jump[0]) * 9 + column == to && isHole(to)
                    && !pegs.contains(to) && pegs.contains((from + to) / 2)) {
                return (from + to) / 2;
            }
        }
        return -1;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (pegs.contains(slot)) {
            chosen = slot;
            draw();
            return;
        }
        int between = chosen < 0 ? -1 : between(chosen, slot);
        if (between < 0) {
            return;
        }
        pegs.remove(chosen);
        pegs.remove(between);
        pegs.add(slot);
        chosen = -1;
        draw();
        boolean canGoOn = pegs.stream().anyMatch(
                peg -> IntStream.range(0, ROWS * 9).anyMatch(hole -> between(peg, hole) >= 0));
        if (!canGoOn) {
            player.sendMessage(pegs.size() == 1 ? ChatColor.GREEN + "Perfect! Only one peg is left."
                    : ChatColor.YELLOW + "No jump is left. You have " + pegs.size() + " pegs.");
            record.add(player, pegs.size());
        }
    }
}
