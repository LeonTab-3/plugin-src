package com.leontab.minichess;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Locale;

class Board extends Versus {

    private static final int SIZE = 6;
    private static final int LEFT = 1; // The first column of the board in the menu

    enum Kind {
        PAWN("SHOVEL"), ROOK("PICKAXE"), KNIGHT("HORSE_ARMOR"), QUEEN("CHESTPLATE"), KING("HELMET");

        private final String item;

        Kind(String item) {
            this.item = item;
        }
    }

    record Piece(int owner, Kind kind) {
    }

    final Piece[][] pieces = new Piece[SIZE][SIZE]; // Row and column
    private int[] chosen;

    Board(Player one, Player two) {
        super(SIZE, "Chess", one, two,
                "Click your piece and then a green field. The first player has iron and moves up. Catch the king!");
        Kind[] back = {Kind.ROOK, Kind.KNIGHT, Kind.QUEEN, Kind.KING, Kind.KNIGHT, Kind.ROOK};
        for (int column = 0; column < SIZE; column++) {
            pieces[0][column] = new Piece(1, back[column]);
            pieces[1][column] = new Piece(1, Kind.PAWN);
            pieces[SIZE - 2][column] = new Piece(0, Kind.PAWN);
            pieces[SIZE - 1][column] = new Piece(0, back[column]);
        }
        draw();
    }

    static int slot(int row, int column) {
        return row * 9 + column + LEFT;
    }

    private void draw() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                Piece piece = pieces[row][column];
                boolean isTarget = chosen != null && canGo(chosen[0], chosen[1], row, column);
                if (piece != null) {
                    set(slot(row, column), Material.valueOf((piece.owner() == 0 ? "IRON_" : "GOLDEN_")
                            + piece.kind().item),
                            players[piece.owner()].getName() + ": " + piece.kind().name().toLowerCase(Locale.ROOT),
                            isTarget ? ChatColor.RED + "Click to take it" : "");
                } else {
                    set(slot(row, column), isTarget ? Material.LIME_STAINED_GLASS_PANE : (row + column) % 2 == 0
                            ? Material.WHITE_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE, " ");
                }
            }
        }
    }

    boolean canGo(int row, int column, int toRow, int toColumn) {
        Piece piece = pieces[row][column];
        Piece target = pieces[toRow][toColumn];
        if (piece == null || target != null && target.owner() == piece.owner()) {
            return false;
        }
        int down = toRow - row;
        int right = toColumn - column;
        int far = Math.max(Math.abs(down), Math.abs(right));
        boolean isStraight = down == 0 || right == 0;
        boolean isDiagonal = Math.abs(down) == Math.abs(right);
        return switch (piece.kind()) {
            case PAWN -> down == (piece.owner() == 0 ? -1 : 1)
                    && (target == null ? right == 0 : Math.abs(right) == 1);
            case KNIGHT -> Math.abs(down * right) == 2;
            case KING -> far == 1;
            case ROOK -> isStraight && isFree(row, column, down, right, far);
            case QUEEN -> (isStraight || isDiagonal) && isFree(row, column, down, right, far);
        };
    }

    private boolean isFree(int row, int column, int down, int right, int far) {
        for (int step = 1; step < far; step++) {
            if (pieces[row + Integer.signum(down) * step][column + Integer.signum(right) * step] != null) {
                return false;
            }
        }
        return true;
    }

    @Override
    void move(int slot) {
        int row = slot / 9;
        int column = slot % 9 - LEFT;
        if (column < 0 || column >= SIZE) {
            return;
        }
        Piece target = pieces[row][column];
        if (target != null && target.owner() == turn) {
            chosen = new int[]{row, column};
            draw();
            return;
        }
        if (chosen == null || !canGo(chosen[0], chosen[1], row, column)) {
            return;
        }
        Piece piece = pieces[chosen[0]][chosen[1]];
        boolean isQueen = piece.kind() == Kind.PAWN && (row == 0 || row == SIZE - 1);
        pieces[row][column] = isQueen ? new Piece(turn, Kind.QUEEN) : piece;
        pieces[chosen[0]][chosen[1]] = null;
        chosen = null;
        draw();
        if (target != null && target.kind() == Kind.KING) {
            win(turn);
        } else {
            nextTurn();
        }
    }
}
