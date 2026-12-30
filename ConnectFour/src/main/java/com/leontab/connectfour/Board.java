package com.leontab.connectfour;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.stream.IntStream;

class Board extends Menu {

    private static final int WIDTH = 9;
    private static final int HEIGHT = 6;
    private static final Material[] PIECES = {Material.RED_CONCRETE, Material.YELLOW_CONCRETE};

    private final Player[] players;
    private final int[] fields = new int[WIDTH * HEIGHT]; // 0 is empty, otherwise the player + 1
    private int turn;
    private boolean finished;

    Board(Player one, Player two) {
        super(HEIGHT, "Connect four");
        players = new Player[]{one, two};
        one.sendMessage(ChatColor.YELLOW + "You are red and begin. Click a column.");
        two.sendMessage(ChatColor.YELLOW + "You are yellow. " + one.getName() + " begins.");
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (finished || !player.equals(players[turn])) {
            return;
        }
        int column = slot % WIDTH;
        for (int row = HEIGHT - 1; row >= 0; row--) {
            int field = row * WIDTH + column;
            if (fields[field] == 0) {
                fields[field] = turn + 1;
                set(field, PIECES[turn], player.getName());
                if (hasFour(field)) {
                    end(ChatColor.GREEN + player.getName() + " has four in a row and wins!");
                } else if (IntStream.of(fields).noneMatch(piece -> piece == 0)) {
                    end(ChatColor.YELLOW + "The grid is full. Nobody wins.");
                } else {
                    turn = 1 - turn;
                    players[turn].playSound(players[turn].getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
                }
                return;
            }
        }
    }

    private boolean hasFour(int field) {
        int[][] ways = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        for (int[] way : ways) {
            if (1 + count(field, way[0], way[1]) + count(field, -way[0], -way[1]) >= 4) {
                return true;
            }
        }
        return false;
    }

    private int count(int field, int stepX, int stepY) {
        int amount = 0;
        int x = field % WIDTH + stepX;
        int y = field / WIDTH + stepY;
        while (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT && fields[y * WIDTH + x] == fields[field]) {
            amount++;
            x += stepX;
            y += stepY;
        }
        return amount;
    }

    private void end(String message) {
        finished = true;
        for (Player player : players) {
            player.sendMessage(message);
        }
    }

    @Override
    void close(Player player) {
        if (!finished) {
            end(ChatColor.RED + player.getName() + " left the game.");
        }
    }
}
