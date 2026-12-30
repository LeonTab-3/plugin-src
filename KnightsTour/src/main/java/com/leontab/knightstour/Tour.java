package com.leontab.knightstour;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.stream.IntStream;

class Tour extends Menu {

    static final int SIZE = 6;
    private static final int LEFT = 1; // The first column of the board in the menu

    final int[] visits = new int[SIZE * SIZE]; // The number of the visit, or 0
    private final Record record;
    private int at = -1;
    int count;

    Tour(Record record) {
        super(SIZE, "Visit every field once");
        this.record = record;
        draw();
    }

    static int slot(int field) {
        return field / SIZE * 9 + field % SIZE + LEFT;
    }

    private boolean canGo(int field) {
        if (visits[field] > 0) {
            return false;
        }
        int right = field % SIZE - at % SIZE;
        int down = field / SIZE - at / SIZE;
        return at < 0 || Math.abs(right * down) == 2;
    }

    private void draw() {
        for (int field = 0; field < visits.length; field++) {
            Material material = field == at ? Material.SADDLE : visits[field] > 0 ? Material.RED_CONCRETE
                    : canGo(field) ? Material.LIME_CONCRETE : Material.GRAY_CONCRETE;
            set(slot(field), material, visits[field] > 0 ? "Visit " + visits[field] : " ");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int column = slot % 9 - LEFT;
        int field = slot / 9 * SIZE + column;
        if (column < 0 || column >= SIZE || !canGo(field)) {
            return;
        }
        at = field;
        visits[field] = ++count;
        draw();
        if (IntStream.range(0, visits.length).noneMatch(this::canGo)) {
            player.sendMessage(count == visits.length ? ChatColor.GREEN + "You visited all fields!"
                    : ChatColor.YELLOW + "The knight is stuck after " + count + " fields.");
            record.add(player, count);
        }
    }
}
