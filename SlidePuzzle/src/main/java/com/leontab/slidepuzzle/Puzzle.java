package com.leontab.slidepuzzle;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Puzzle extends Menu {

    private static final int SIZE = 4;

    final int[] tiles = IntStream.range(1, SIZE * SIZE + 1).map(i -> i % (SIZE * SIZE)).toArray(); // 0 is the gap
    private final Record record;
    private int moves;
    private boolean finished;

    Puzzle(Record record) {
        super(SIZE, "Slide the numbers");
        this.record = record;
        // Mixed by real moves, because half of all orders cannot be solved
        do {
            for (int i = 0; i < 400; i++) {
                slide(ThreadLocalRandom.current().nextInt(tiles.length));
            }
        } while (isSolved());
        draw();
    }

    private void draw() {
        for (int i = 0; i < tiles.length; i++) {
            int slot = i / SIZE * 9 + i % SIZE + 2;
            if (tiles[i] == 0) {
                getInventory().setItem(slot, null);
            } else {
                set(slot, Material.OAK_PLANKS, String.valueOf(tiles[i]));
                getInventory().getItem(slot).setAmount(tiles[i]);
            }
        }
    }

    /** Moves a tile into the gap next to it. Returns false if there is none. */
    boolean slide(int place) {
        int gap = IntStream.range(0, tiles.length).filter(i -> tiles[i] == 0).findFirst().orElseThrow();
        if (Math.abs(place % SIZE - gap % SIZE) + Math.abs(place / SIZE - gap / SIZE) != 1) {
            return false;
        }
        tiles[gap] = tiles[place];
        tiles[place] = 0;
        return true;
    }

    boolean isSolved() {
        return IntStream.range(0, tiles.length - 1).allMatch(i -> tiles[i] == i + 1);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 2;
        if (finished || x < 0 || x >= SIZE || !slide(slot / 9 * SIZE + x)) {
            return;
        }
        moves++;
        draw();
        if (isSolved()) {
            finished = true;
            player.sendMessage(ChatColor.GREEN + "Solved with " + moves + " moves!");
            record.add(player, moves);
        }
    }
}
