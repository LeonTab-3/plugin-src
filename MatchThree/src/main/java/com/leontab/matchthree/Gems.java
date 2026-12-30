package com.leontab.matchthree;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Gems extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 6;
    private static final Material[] KINDS = {null, Material.DIAMOND, Material.EMERALD, Material.REDSTONE,
            Material.LAPIS_LAZULI, Material.GOLD_INGOT, Material.AMETHYST_SHARD};

    final int[] gems = new int[WIDTH * HEIGHT]; // 0 is empty for a moment
    private final Record record;
    private int chosen = -1;
    private int points;
    int movesLeft = 20;

    Gems(Record record) {
        super(HEIGHT, "Three in a row");
        this.record = record;
        mix();
        draw();
    }

    /** A new field without rows, but with at least one move. */
    private void mix() {
        do {
            Arrays.fill(gems, 0);
            do {
                fill();
            } while (remove() > 0);
        } while (!hasMove());
    }

    private void fill() {
        for (int i = 0; i < gems.length; i++) {
            if (gems[i] == 0) {
                gems[i] = ThreadLocalRandom.current().nextInt(KINDS.length - 1) + 1;
            }
        }
    }

    private void draw() {
        for (int i = 0; i < gems.length; i++) {
            set(i, i == chosen ? Material.NETHER_STAR : KINDS[gems[i]], points + " points",
                    ChatColor.GRAY + "" + movesLeft + " moves left");
        }
    }

    /** All gems that stand in a row of three or more. */
    Set<Integer> rows() {
        Set<Integer> found = new HashSet<>();
        for (int i = 0; i < gems.length; i++) {
            if (i % WIDTH < WIDTH - 2 && gems[i] != 0 && gems[i] == gems[i + 1] && gems[i] == gems[i + 2]) {
                found.addAll(List.of(i, i + 1, i + 2));
            }
            if (i / WIDTH < HEIGHT - 2 && gems[i] != 0 && gems[i] == gems[i + WIDTH]
                    && gems[i] == gems[i + 2 * WIDTH]) {
                found.addAll(List.of(i, i + WIDTH, i + 2 * WIDTH));
            }
        }
        return found;
    }

    /** Takes all rows away, lets the gems above fall and returns how many were removed. */
    private int remove() {
        Set<Integer> found = rows();
        found.forEach(gem -> gems[gem] = 0);
        for (int x = 0; x < WIDTH; x++) {
            int free = HEIGHT - 1;
            for (int y = HEIGHT - 1; y >= 0; y--) {
                int gem = gems[y * WIDTH + x];
                if (gem != 0) {
                    gems[y * WIDTH + x] = 0;
                    gems[free * WIDTH + x] = gem;
                    free--;
                }
            }
        }
        return found.size();
    }

    private void swap(int one, int two) {
        int gem = gems[one];
        gems[one] = gems[two];
        gems[two] = gem;
    }

    private boolean isMove(int one, int two) {
        swap(one, two);
        boolean isGood = !rows().isEmpty();
        swap(one, two);
        return isGood;
    }

    boolean hasMove() {
        for (int i = 0; i < gems.length; i++) {
            if (i % WIDTH < WIDTH - 1 && isMove(i, i + 1) || i / WIDTH < HEIGHT - 1 && isMove(i, i + WIDTH)) {
                return true;
            }
        }
        return false;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (movesLeft == 0) {
            return;
        }
        int old = chosen;
        boolean isNext = old >= 0 && Math.abs(old % WIDTH - slot % WIDTH) + Math.abs(old / WIDTH - slot / WIDTH) == 1;
        if (!isNext) {
            chosen = slot;
            draw();
            return;
        }
        chosen = -1;
        if (isMove(old, slot)) {
            swap(old, slot);
            movesLeft--;
            int factor = 1;
            for (int removed = remove(); removed > 0; removed = remove()) {
                points += removed * 10 * factor++;
                fill();
            }
            if (!hasMove()) {
                mix();
            }
        }
        draw();
        if (movesLeft == 0) {
            player.sendMessage(ChatColor.GREEN + "No moves left. You have " + points + " points.");
            record.add(player, points);
        }
    }
}
