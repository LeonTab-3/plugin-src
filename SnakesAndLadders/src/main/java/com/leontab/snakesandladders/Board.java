package com.leontab.snakesandladders;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

class Board extends Versus {

    static final int LAST = 53;
    private static final Material[] COLORS = {Material.RED_CONCRETE, Material.BLUE_CONCRETE};

    final int[] places = new int[2];
    final Map<Integer, Integer> jumps = new HashMap<>(); // From a field to another one

    Board(Player one, Player two) {
        super(6, "Snakes and Ladders", one, two, "Click to roll the die. The first player is red.");
        ThreadLocalRandom random = ThreadLocalRandom.current();
        while (jumps.size() < 8) {
            int from = random.nextInt(1, LAST);
            int to = random.nextInt(1, LAST);
            boolean isUp = jumps.size() < 4;
            // Every jump goes at least one row, and never leads to another one
            if ((isUp ? to - from : from - to) >= 9 && isFree(from) && isFree(to)) {
                jumps.put(from, to);
            }
        }
        draw();
    }

    private boolean isFree(int field) {
        return !jumps.containsKey(field) && !jumps.containsValue(field);
    }

    /** Every second row goes to the left. */
    static int slotOf(int field) {
        int row = field / 9;
        return (5 - row) * 9 + (row % 2 == 0 ? field % 9 : 8 - field % 9);
    }

    void draw() {
        for (int field = 0; field <= LAST; field++) {
            Integer to = jumps.get(field);
            String name = "Field " + (field + 1);
            if (places[0] == field || places[1] == field) {
                boolean both = places[0] == places[1];
                set(slotOf(field), both ? Material.PURPLE_CONCRETE : COLORS[places[0] == field ? 0 : 1],
                        both ? "Both players" : players[places[0] == field ? 0 : 1].getName(), name);
            } else if (to != null) {
                set(slotOf(field), to > field ? Material.LADDER : Material.STRING, name,
                        (to > field ? "A ladder up to " : "A snake down to ") + (to + 1));
            } else {
                set(slotOf(field), field == LAST ? Material.GOLD_BLOCK : Material.WHITE_STAINED_GLASS_PANE,
                        field == LAST ? "Finish" : name);
            }
        }
    }

    @Override
    void move(int slot) {
        roll(ThreadLocalRandom.current().nextInt(1, 7));
    }

    void roll(int number) {
        int next = places[turn] + number;
        String text = ChatColor.YELLOW + players[turn].getName() + " rolled " + number;
        if (next > LAST) {
            text += " and needs " + (LAST - places[turn]) + ".";
        } else {
            places[turn] = jumps.getOrDefault(next, next);
            text += places[turn] > next ? ". A ladder!" : places[turn] < next ? ". A snake!" : ".";
        }
        for (Player player : players) {
            player.sendMessage(text);
        }
        draw();
        if (places[turn] == LAST) {
            win(turn);
        } else {
            nextTurn();
        }
    }
}
