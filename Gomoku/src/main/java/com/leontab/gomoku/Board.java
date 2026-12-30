package com.leontab.gomoku;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

class Board extends Menu {

    private static final int WIDTH = 9;
    private static final int GOAL = 5;
    private static final Material[] PIECES = {Material.BLACK_WOOL, Material.WHITE_WOOL};

    private final Map<Integer, Player> pieces = new HashMap<>();
    private final Player[] players;
    private int turn;
    private boolean finished;

    Board(Player one, Player two) {
        super(6, "Five in a row");
        players = new Player[]{one, two};
        for (int slot = 0; slot < 54; slot++) {
            set(slot, Material.BROWN_STAINED_GLASS_PANE, " ");
        }
        tell(ChatColor.YELLOW + one.getName() + " is black and begins.");
    }

    private void tell(String text) {
        for (Player player : players) {
            player.sendMessage(text);
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (finished || !player.equals(players[turn]) || pieces.containsKey(slot)) {
            return;
        }
        pieces.put(slot, player);
        set(slot, PIECES[turn], player.getName());
        if (hasRow(slot, player)) {
            finished = true;
            tell(ChatColor.GREEN + player.getName() + " has five in a row and wins!");
        } else if (pieces.size() == 54) {
            finished = true;
            tell(ChatColor.YELLOW + "The board is full. Nobody wins.");
        }
        turn = 1 - turn;
    }

    private boolean hasRow(int slot, Player player) {
        int[][] ways = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        for (int[] way : ways) {
            int length = 1;
            for (int sign : new int[]{1, -1}) {
                int x = slot % WIDTH + sign * way[0];
                int y = slot / WIDTH + sign * way[1];
                // Without a check of the side a row could go on in the next line
                while (x >= 0 && x < WIDTH && player.equals(pieces.get(y * WIDTH + x))) {
                    length++;
                    x += sign * way[0];
                    y += sign * way[1];
                }
            }
            if (length >= GOAL) {
                return true;
            }
        }
        return false;
    }

    @Override
    void close(Player player) {
        if (!finished) {
            finished = true;
            tell(ChatColor.RED + player.getName() + " left the game.");
        }
    }
}
