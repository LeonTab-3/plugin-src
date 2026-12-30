package com.leontab.reversi;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

class Board extends Menu {

    private static final int SIZE = 6;
    private static final Material[] PIECES = {Material.BLACK_CONCRETE, Material.WHITE_CONCRETE};

    private final Player[] players;
    private final int[] fields = new int[SIZE * SIZE]; // 0 is empty, otherwise the player + 1
    private int turn;
    private boolean finished;

    Board(Player one, Player two) {
        super(SIZE, "Reversi");
        players = new Player[]{one, two};
        fields[14] = 2;
        fields[15] = 1;
        fields[20] = 1;
        fields[21] = 2;
        one.sendMessage(ChatColor.YELLOW + "You are black and begin.");
        two.sendMessage(ChatColor.YELLOW + "You are white. " + one.getName() + " begins.");
        draw();
    }

    /** Returns the pieces that would change if the player plays here. */
    private List<Integer> turned(int side, int field) {
        List<Integer> all = new ArrayList<>();
        if (fields[field] != 0) {
            return all;
        }
        for (int stepX = -1; stepX <= 1; stepX++) {
            for (int stepY = -1; stepY <= 1; stepY++) {
                List<Integer> line = new ArrayList<>();
                int x = field % SIZE + stepX;
                int y = field / SIZE + stepY;
                while (x >= 0 && x < SIZE && y >= 0 && y < SIZE && fields[y * SIZE + x] == 2 - side) {
                    line.add(y * SIZE + x);
                    x += stepX;
                    y += stepY;
                }
                if (x >= 0 && x < SIZE && y >= 0 && y < SIZE && fields[y * SIZE + x] == side + 1) {
                    all.addAll(line);
                }
            }
        }
        return all;
    }

    private boolean canPlay(int side) {
        return IntStream.range(0, fields.length).anyMatch(field -> !turned(side, field).isEmpty());
    }

    private void draw() {
        for (int field = 0; field < fields.length; field++) {
            int slot = field / SIZE * 9 + field % SIZE + 1;
            if (fields[field] > 0) {
                set(slot, PIECES[fields[field] - 1], players[fields[field] - 1].getName());
            } else if (!finished && !turned(turn, field).isEmpty()) {
                set(slot, turn == 0 ? Material.BLACK_STAINED_GLASS_PANE : Material.WHITE_STAINED_GLASS_PANE,
                        players[turn].getName() + " can play here");
            } else {
                set(slot, Material.GREEN_STAINED_GLASS_PANE, " ");
            }
        }
    }

    int count(int side) {
        return (int) IntStream.of(fields).filter(piece -> piece == side + 1).count();
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 1;
        if (finished || !player.equals(players[turn]) || x < 0 || x >= SIZE) {
            return;
        }
        int field = slot / 9 * SIZE + x;
        List<Integer> changes = turned(turn, field);
        if (changes.isEmpty()) {
            return;
        }
        fields[field] = turn + 1;
        for (int change : changes) {
            fields[change] = turn + 1;
        }
        if (canPlay(1 - turn)) {
            turn = 1 - turn;
        } else if (canPlay(turn)) {
            tell(ChatColor.YELLOW + players[1 - turn].getName() + " cannot play and has to wait.");
        } else {
            finished = true;
            int black = count(0);
            int white = count(1);
            tell(ChatColor.GREEN + (black == white ? "Nobody wins" : players[black > white ? 0 : 1].getName() + " wins")
                    + " with " + Math.max(black, white) + " to " + Math.min(black, white) + "!");
        }
        draw();
    }

    private void tell(String text) {
        for (Player player : players) {
            player.sendMessage(text);
        }
    }

    @Override
    void close(Player player) {
        if (!finished) {
            finished = true;
            tell(ChatColor.RED + player.getName() + " left the game.");
        }
    }
}
