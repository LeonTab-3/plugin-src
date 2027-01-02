package com.leontab.ludo;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Board extends Versus {

    static final int TOKENS = 3;
    static final int DIE = 22;
    static final int WAY = 26; // Fields around the board, the goal comes after them
    private static final int[] BASES = {11, 40}; // The first of three slots
    private static final int[] GOALS = {20, 33};
    private static final Material[] COLORS = {Material.RED_CONCRETE, Material.BLUE_CONCRETE};
    private static final Material[] STARTS = {Material.RED_STAINED_GLASS_PANE, Material.BLUE_STAINED_GLASS_PANE};

    // How far every token is: -1 in the base, then the fields from the own start
    final int[][] tokens = {{0, -1, -1}, {0, -1, -1}};
    int die; // 0 before the roll

    Board(Player one, Player two) {
        super(6, "Ludo", one, two, "Click the paper to roll the die, then click a token. The first player is red.");
        draw();
    }

    /** Clockwise from the upper left corner. */
    static int slotOfField(int field) {
        if (field < 9) {
            return field;
        } else if (field < 13) {
            return (field - 8) * 9 + 8;
        } else if (field < 22) {
            return 45 + 8 - (field - 13);
        }
        return (26 - field) * 9;
    }

    private static int fieldOf(int player, int way) {
        return (way + player * WAY / 2) % WAY;
    }

    int slotOf(int player, int token) {
        int way = tokens[player][token];
        return way < 0 ? BASES[player] + token : way == WAY ? GOALS[player] : slotOfField(fieldOf(player, way));
    }

    boolean canMove(int token) {
        int way = tokens[turn][token];
        int goal = way < 0 ? 0 : way + die;
        return (way >= 0 || die == 6) && way < WAY && goal <= WAY
                && (goal == WAY || IntStream.of(tokens[turn]).noneMatch(other -> other == goal));
    }

    void draw() {
        for (int slot = 0; slot < 54; slot++) {
            getInventory().setItem(slot, null);
        }
        for (int field = 0; field < WAY; field++) {
            set(slotOfField(field), field == 0 ? STARTS[0] : field == WAY / 2 ? STARTS[1]
                    : Material.WHITE_STAINED_GLASS_PANE, " ");
        }
        set(DIE, Material.PAPER, die == 0 ? players[turn].getName() + ": click to roll" : "Rolled: " + die);
        for (int player = 0; player < 2; player++) {
            int done = 0;
            for (int token = 0; token < TOKENS; token++) {
                if (tokens[player][token] == WAY) {
                    done++;
                } else {
                    set(slotOf(player, token), COLORS[player], players[player].getName());
                }
            }
            set(GOALS[player], STARTS[player], "Goal: " + done + " of " + TOKENS);
        }
    }

    @Override
    void move(int slot) {
        if (die == 0) {
            if (slot == DIE) {
                roll(ThreadLocalRandom.current().nextInt(1, 7));
            }
            return;
        }
        for (int token = 0; token < TOKENS; token++) {
            if (slotOf(turn, token) == slot && canMove(token)) {
                go(token);
                return;
            }
        }
    }

    void roll(int number) {
        die = number;
        for (Player player : players) {
            player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 1, 1);
        }
        if (IntStream.range(0, TOKENS).noneMatch(this::canMove)) {
            for (Player player : players) {
                player.sendMessage(ChatColor.YELLOW + players[turn].getName() + " rolled " + number
                        + " and cannot move.");
            }
            die = 0;
            nextTurn();
        }
        draw();
    }

    private void go(int token) {
        boolean again = die == 6;
        int way = tokens[turn][token] < 0 ? 0 : tokens[turn][token] + die;
        tokens[turn][token] = way;
        die = 0;
        int other = 1 - turn;
        for (int i = 0; i < TOKENS; i++) {
            int theirs = tokens[other][i];
            if (way < WAY && theirs >= 0 && theirs < WAY && fieldOf(other, theirs) == fieldOf(turn, way)) {
                tokens[other][i] = -1;
                players[other].sendMessage(ChatColor.RED + "Your token has to go back.");
            }
        }
        if (IntStream.of(tokens[turn]).allMatch(done -> done == WAY)) {
            draw();
            win(turn);
            return;
        }
        if (!again) {
            nextTurn();
        }
        draw();
    }
}
