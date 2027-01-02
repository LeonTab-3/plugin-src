package com.leontab.snakesandladders;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** A menu in which two players take turns. Both look at the same one. */
abstract class Versus extends Menu {

    final Player[] players;
    int turn;
    boolean finished;

    Versus(int rows, String title, Player one, Player two, String rules) {
        super(rows, title);
        players = new Player[]{one, two};
        for (Player player : players) {
            player.sendMessage(ChatColor.YELLOW + rules);
            player.sendMessage(ChatColor.YELLOW + one.getName() + " begins.");
        }
    }

    /** The player whose turn it is clicked this slot. */
    abstract void move(int slot);

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (!finished && player.equals(players[turn])) {
            move(slot);
        }
    }

    void nextTurn() {
        turn = 1 - turn;
        players[turn].playSound(players[turn].getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
    }

    void win(int winner) {
        end(ChatColor.GREEN + players[winner].getName() + " wins!");
    }

    void end(String message) {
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
