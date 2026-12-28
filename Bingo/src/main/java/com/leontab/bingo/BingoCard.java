package com.leontab.bingo;

import org.bukkit.Material;

import java.util.List;
import java.util.Set;

/** Nine items in three rows. */
record BingoCard(List<Material> items) {

    static final int SIZE = 9;

    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}};

    /** Checks whether these items fill a row, a column or a diagonal. */
    boolean isWon(Set<Material> found) {
        for (int[] line : LINES) {
            if (found.contains(items.get(line[0])) && found.contains(items.get(line[1]))
                    && found.contains(items.get(line[2]))) {
                return true;
            }
        }
        return false;
    }
}
