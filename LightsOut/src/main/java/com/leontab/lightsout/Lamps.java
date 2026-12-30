package com.leontab.lightsout;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

class Lamps extends Menu {

    private static final int SIZE = 5;

    final boolean[] on = new boolean[SIZE * SIZE];
    private final Record record;
    private int moves;

    Lamps(Record record) {
        super(SIZE, "Turn all lamps off");
        this.record = record;
        // Mixed by real moves, so every puzzle has a solution
        do {
            for (int i = 0; i < 12; i++) {
                press(ThreadLocalRandom.current().nextInt(on.length));
            }
        } while (isDark());
        draw();
    }

    void press(int lamp) {
        int x = lamp % SIZE;
        int y = lamp / SIZE;
        for (int[] step : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int otherX = x + step[0];
            int otherY = y + step[1];
            if (otherX >= 0 && otherX < SIZE && otherY >= 0 && otherY < SIZE) {
                on[otherY * SIZE + otherX] ^= true;
            }
        }
    }

    boolean isDark() {
        for (boolean lamp : on) {
            if (lamp) {
                return false;
            }
        }
        return true;
    }

    private void draw() {
        for (int lamp = 0; lamp < on.length; lamp++) {
            // Two columns stay empty on the left, so that it is in the middle
            set(lamp / SIZE * 9 + lamp % SIZE + 2, on[lamp] ? Material.GLOWSTONE : Material.COAL_BLOCK,
                    on[lamp] ? "On" : "Off");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 2;
        if (x < 0 || x >= SIZE || isDark()) {
            return;
        }
        press(slot / 9 * SIZE + x);
        moves++;
        draw();
        if (isDark()) {
            player.sendMessage(ChatColor.GREEN + "It is dark! You needed " + moves + " moves.");
            record.add(player, moves);
        }
    }
}
