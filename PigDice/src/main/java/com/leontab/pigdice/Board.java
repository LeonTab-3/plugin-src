package com.leontab.pigdice;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

class Board extends Versus {

    static final int ROLL = 11;
    static final int HOLD = 15;
    private static final int GOAL = 50;

    final int[] points = new int[2];
    private int round; // Points that are not safe yet

    Board(Player one, Player two) {
        super(3, "Pig dice", one, two, "Roll and collect, then keep the points. A one takes all points of your turn.");
        draw("Roll the dice");
    }

    private void draw(String roll) {
        set(ROLL, Material.QUARTZ_BLOCK, roll);
        set(HOLD, Material.CHEST, "Keep " + round + " points");
        for (int i = 0; i < 2; i++) {
            set(3 + i * 2, i == turn ? Material.LIME_CONCRETE : Material.GRAY_CONCRETE,
                    players[i].getName() + ": " + points[i]);
        }
    }

    @Override
    void move(int slot) {
        if (slot == ROLL) {
            roll(ThreadLocalRandom.current().nextInt(6) + 1);
        } else if (slot == HOLD && round > 0) {
            keep();
        }
    }

    void roll(int number) {
        if (number == 1) {
            round = 0;
            nextTurn();
            draw("A 1! Now it is the turn of " + players[turn].getName());
        } else {
            round += number;
            draw("A " + number + "! Roll again?");
        }
    }

    private void keep() {
        points[turn] += round;
        round = 0;
        if (points[turn] >= GOAL) {
            win(turn);
        } else {
            nextTurn();
        }
        draw("Roll the dice");
    }
}
