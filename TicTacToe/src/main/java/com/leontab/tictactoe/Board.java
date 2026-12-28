package com.leontab.tictactoe;

/** The nine fields of a game. Player 1 begins. */
class Board {

    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}};

    private final int[] fields = new int[9]; // 0 = free, otherwise the number of the player
    private int turn = 1;

    int get(int field) {
        return fields[field];
    }

    int getTurn() {
        return turn;
    }

    /** Returns false if the field is not free. */
    boolean play(int field) {
        if (fields[field] != 0) {
            return false;
        }
        fields[field] = turn;
        turn = 3 - turn;
        return true;
    }

    /** Returns the number of the winner, or 0. */
    int winner() {
        for (int[] line : LINES) {
            int first = fields[line[0]];
            if (first != 0 && first == fields[line[1]] && first == fields[line[2]]) {
                return first;
            }
        }
        return 0;
    }

    boolean isFull() {
        for (int field : fields) {
            if (field == 0) {
                return false;
            }
        }
        return true;
    }
}
