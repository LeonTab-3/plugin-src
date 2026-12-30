package com.leontab.battleship;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Battle {

    static final int FIELDS = 27;
    private static final int[] SHIPS = {4, 3, 2};

    /** What one player sees. */
    private class Sea extends Menu {

        private final int side;

        private Sea(int side) {
            super(6, "Shoot into the upper half");
            this.side = side;
        }

        private void draw() {
            for (int field = 0; field < FIELDS; field++) {
                boolean hit = shots[side][field];
                boolean enemy = ships[1 - side][field];
                set(field, !hit ? Material.LIGHT_BLUE_STAINED_GLASS_PANE : enemy ? Material.FIRE_CHARGE
                        : Material.WHITE_STAINED_GLASS_PANE, !hit ? "Shoot" : enemy ? "Hit" : "Water");
                boolean isShot = shots[1 - side][field];
                set(FIELDS + field, ships[side][field] ? isShot ? Material.FIRE_CHARGE : Material.OAK_BOAT
                        : isShot ? Material.WHITE_STAINED_GLASS_PANE : Material.BLUE_STAINED_GLASS_PANE,
                        ships[side][field] ? "Your ship" : "Your sea");
            }
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            if (slot < FIELDS) {
                shoot(side, slot);
            }
        }

        @Override
        void close(Player player) {
            if (!finished) {
                end(ChatColor.RED + player.getName() + " left the battle.");
            }
        }
    }

    final boolean[][] ships = {hide(), hide()};
    private final boolean[][] shots = new boolean[2][FIELDS]; // The first index is the one who shoots
    private final Player[] players;
    private final Sea[] seas = {new Sea(0), new Sea(1)};
    private int turn;
    private boolean finished;

    Battle(Player one, Player two) {
        players = new Player[]{one, two};
    }

    /** Puts the ships side by side into the 9x3 fields without touching each other. */
    static boolean[] hide() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        boolean[] fields = new boolean[FIELDS];
        for (int length : SHIPS) {
            int start;
            do {
                start = random.nextInt(3) * 9 + random.nextInt(9 - length + 1);
            } while (!isFree(fields, start, length));
            Arrays.fill(fields, start, start + length, true);
        }
        return fields;
    }

    private static boolean isFree(boolean[] fields, int start, int length) {
        int from = start % 9 == 0 ? start : start - 1;
        int to = (start + length) % 9 == 0 ? start + length : start + length + 1;
        for (int field = from; field < to; field++) {
            if (fields[field]) {
                return false;
            }
        }
        return true;
    }

    void begin() {
        for (int side = 0; side < 2; side++) {
            seas[side].draw();
            seas[side].open(players[side]);
            players[side].sendMessage(ChatColor.YELLOW + (side == 0 ? "You begin." : players[0].getName()
                    + " begins."));
        }
    }

    void shoot(int side, int field) {
        if (finished || side != turn || shots[side][field]) {
            return;
        }
        shots[side][field] = true;
        boolean hit = ships[1 - side][field];
        seas[0].draw();
        seas[1].draw();
        for (Player player : players) {
            player.playSound(player.getLocation(), hit ? Sound.ENTITY_GENERIC_EXPLODE : Sound.ENTITY_GENERIC_SPLASH, 1,
                    1);
        }
        if (!hit) {
            turn = 1 - turn;
            players[turn].sendMessage(ChatColor.YELLOW + "It is your turn.");
        } else if (IntStream.range(0, FIELDS).noneMatch(i -> ships[1 - side][i] && !shots[side][i])) {
            end(ChatColor.GREEN + players[side].getName() + " sank all ships and wins!");
        }
    }

    private void end(String text) {
        finished = true;
        for (Player player : players) {
            player.sendMessage(text);
        }
    }
}
