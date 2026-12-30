package com.leontab.checkers;

import org.bukkit.Material;
import org.bukkit.entity.Player;

class Board extends Versus {

    private static final int SIZE = 6;
    private static final int LEFT = 1; // The first column of the board in the menu

    /** A piece of a player. Kings also move backwards. */
    record Piece(int owner, boolean isKing) {
    }

    final Piece[][] pieces = new Piece[SIZE][SIZE]; // Row and column
    private int[] chosen;
    private boolean mustJump; // The chosen piece has jumped and can go on

    Board(Player one, Player two) {
        super(SIZE, "Checkers", one, two,
                "Click your piece and then a dark field. The first player is white and moves up.");
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                if (isDark(row, column) && (row < 2 || row >= SIZE - 2)) {
                    pieces[row][column] = new Piece(row < 2 ? 1 : 0, false);
                }
            }
        }
        draw();
    }

    static int slot(int row, int column) {
        return row * 9 + column + LEFT;
    }

    private static boolean isDark(int row, int column) {
        return (row + column) % 2 == 1;
    }

    void draw() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                Piece piece = pieces[row][column];
                boolean isChosen = chosen != null && chosen[0] == row && chosen[1] == column;
                if (piece == null) {
                    set(slot(row, column), isDark(row, column) ? Material.BLACK_STAINED_GLASS_PANE
                            : Material.WHITE_STAINED_GLASS_PANE, " ");
                } else {
                    Material material = piece.owner() == 0
                            ? piece.isKing() ? Material.QUARTZ_BLOCK : Material.WHITE_WOOL
                            : piece.isKing() ? Material.REDSTONE_BLOCK : Material.RED_WOOL;
                    set(slot(row, column), isChosen ? Material.LIME_WOOL : material,
                            players[piece.owner()].getName() + (piece.isKing() ? " (king)" : ""));
                }
            }
        }
    }

    /** Returns 0 if the piece cannot go there, 1 for a step and 2 for a jump. */
    private int distance(int row, int column, int toRow, int toColumn) {
        Piece piece = pieces[row][column];
        if (toRow < 0 || toRow >= SIZE || toColumn < 0 || toColumn >= SIZE || pieces[toRow][toColumn] != null) {
            return 0;
        }
        int steps = Math.abs(toRow - row);
        int forward = piece.owner() == 0 ? -1 : 1;
        if (steps != Math.abs(toColumn - column) || steps < 1 || steps > 2
                || !piece.isKing() && Integer.signum(toRow - row) != forward) {
            return 0;
        }
        Piece between = steps == 2 ? pieces[(row + toRow) / 2][(column + toColumn) / 2] : null;
        return steps == 1 || between != null && between.owner() != piece.owner() ? steps : 0;
    }

    private boolean canMove(int row, int column, boolean onlyJumps) {
        for (int steps = onlyJumps ? 2 : 1; steps <= 2; steps++) {
            for (int down : new int[]{-steps, steps}) {
                for (int right : new int[]{-steps, steps}) {
                    if (distance(row, column, row + down, column + right) > 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    void move(int slot) {
        int row = slot / 9;
        int column = slot % 9 - LEFT;
        if (column < 0 || column >= SIZE) {
            return;
        }
        Piece piece = pieces[row][column];
        if (piece != null) {
            if (piece.owner() == turn && !mustJump) {
                chosen = new int[]{row, column};
                draw();
            }
            return;
        }
        int distance = chosen == null ? 0 : distance(chosen[0], chosen[1], row, column);
        if (distance == 0 || mustJump && distance == 1) {
            return;
        }
        piece = pieces[chosen[0]][chosen[1]];
        pieces[chosen[0]][chosen[1]] = null;
        pieces[row][column] = row == (piece.owner() == 0 ? 0 : SIZE - 1) ? new Piece(piece.owner(), true) : piece;
        if (distance == 2) {
            pieces[(chosen[0] + row) / 2][(chosen[1] + column) / 2] = null;
        }
        mustJump = distance == 2 && canMove(row, column, true);
        chosen = mustJump ? new int[]{row, column} : null;
        draw();
        if (!canPlay(1 - turn)) {
            win(turn);
        } else if (!mustJump) {
            nextTurn();
        }
    }

    private boolean canPlay(int player) {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                Piece piece = pieces[row][column];
                if (piece != null && piece.owner() == player && (mustJump || canMove(row, column, false))) {
                    return true;
                }
            }
        }
        return false;
    }
}
