package com.leontab.iceslide;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

class Lake extends Menu {

    static final int WIDTH = 9;
    static final int SIZE = WIDTH * 6;

    final boolean[] rocks = new boolean[SIZE];
    int player;
    int goal;
    private final Record record;
    private int moves;

    Lake(Record record) {
        super(6, "Slide to the emerald");
        this.record = record;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        do {
            for (int field = 0; field < SIZE; field++) {
                rocks[field] = random.nextInt(6) == 0;
            }
            player = random.nextInt(SIZE);
            rocks[player] = false;
            goal = random.nextInt(SIZE);
        } while (shortest() < 4);
        draw();
    }

    /** Where somebody stops who slides from this field. */
    int slide(int field, int right, int down) {
        int now = field;
        while (true) {
            int x = now % WIDTH + right;
            int y = now / WIDTH + down;
            if (x < 0 || x >= WIDTH || y < 0 || y >= SIZE / WIDTH || rocks[y * WIDTH + x]) {
                return now;
            }
            now = y * WIDTH + x;
        }
    }

    /** The moves of the best solution, or -1 if there is none. */
    int shortest() {
        Map<Integer, Integer> steps = new HashMap<>(Map.of(player, 0));
        Deque<Integer> open = new ArrayDeque<>(steps.keySet());
        while (!open.isEmpty()) {
            int field = open.poll();
            if (field == goal) {
                return steps.get(field);
            }
            for (int[] way : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int next = slide(field, way[0], way[1]);
                if (steps.putIfAbsent(next, steps.get(field) + 1) == null) {
                    open.add(next);
                }
            }
        }
        return -1;
    }

    private void draw() {
        for (int field = 0; field < SIZE; field++) {
            if (field == player) {
                set(field, Material.PLAYER_HEAD, "You");
            } else if (field == goal) {
                set(field, Material.EMERALD, "Stop here");
            } else if (rocks[field]) {
                set(field, Material.STONE, "Rock");
            } else {
                set(field, Material.LIGHT_BLUE_STAINED_GLASS_PANE, " ");
            }
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        int right = Integer.signum(slot % WIDTH - player % WIDTH);
        int down = Integer.signum(slot / WIDTH - player / WIDTH);
        if (player == goal || (right == 0) == (down == 0)) {
            return;
        }
        int next = slide(player, right, down);
        if (next == player) {
            return;
        }
        player = next;
        moves++;
        draw();
        if (player == goal) {
            who.sendMessage(ChatColor.GREEN + "You got there with " + moves + " moves!");
            record.add(who, moves);
        }
    }
}
