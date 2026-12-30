package com.leontab.colorsort;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

class Glasses extends Menu {

    private static final int HEIGHT = 4;
    private static final int COLORS = 6;
    private static final Material[] MATERIALS = {Material.RED_CONCRETE, Material.YELLOW_CONCRETE,
            Material.LIME_CONCRETE, Material.LIGHT_BLUE_CONCRETE, Material.PURPLE_CONCRETE, Material.WHITE_CONCRETE};

    final List<Deque<Integer>> glasses = new ArrayList<>(); // The first color is on top
    private final Record record;
    private int chosen = -1;
    private int moves;

    Glasses(Record record) {
        super(HEIGHT + 1, "Sort the colors");
        this.record = record;
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < COLORS * HEIGHT; i++) {
            all.add(i % COLORS);
        }
        do {
            Collections.shuffle(all);
            glasses.clear();
            for (int glass = 0; glass < 9; glass++) {
                int start = glass * HEIGHT;
                glasses.add(new ArrayDeque<>(glass < COLORS ? all.subList(start, start + HEIGHT) : List.of()));
            }
        } while (isSorted());
        draw();
    }

    boolean isSorted() {
        return glasses.stream().allMatch(glass -> glass.isEmpty()
                || glass.size() == HEIGHT && glass.stream().distinct().count() == 1);
    }

    private void draw() {
        getInventory().clear();
        for (int glass = 0; glass < 9; glass++) {
            int row = HEIGHT - glasses.get(glass).size();
            for (int color : glasses.get(glass)) {
                set(row * 9 + glass, MATERIALS[color], " ");
                row++;
            }
            set(HEIGHT * 9 + glass, glass == chosen ? Material.LIME_STAINED_GLASS : Material.GLASS,
                    glass == chosen ? "Pour into another glass" : "Glass " + (glass + 1));
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int glass = slot % 9;
        if (isSorted()) {
            return;
        }
        if (chosen < 0) {
            chosen = glasses.get(glass).isEmpty() ? -1 : glass;
        } else {
            if (glass != chosen && pour(glasses.get(chosen), glasses.get(glass))) {
                moves++;
            }
            chosen = -1;
        }
        draw();
        if (isSorted()) {
            player.sendMessage(ChatColor.GREEN + "Sorted with " + moves + " moves!");
            record.add(player, moves);
        }
    }

    /** Pours everything with the color on top. It only fits on the same color or into an empty glass. */
    static boolean pour(Deque<Integer> from, Deque<Integer> to) {
        int color = from.peek();
        if (!to.isEmpty() && to.peek() != color || to.size() == HEIGHT) {
            return false;
        }
        while (!from.isEmpty() && from.peek() == color && to.size() < HEIGHT) {
            to.push(from.pop());
        }
        return true;
    }
}
