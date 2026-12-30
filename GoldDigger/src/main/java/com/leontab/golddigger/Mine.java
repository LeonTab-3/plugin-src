package com.leontab.golddigger;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Mine extends Menu {

    static final int CHEST = 8;
    private static final int SIZE = 5;
    private static final int CREEPERS = 5;
    private static final int STAKE = 4;

    final Set<Integer> creepers = new HashSet<>(); // Their fields
    private final Set<Integer> open = new HashSet<>();
    private boolean isPlaying;

    Mine() {
        super(SIZE, "Dig for gold");
        draw();
    }

    static int slot(int field) {
        return field / SIZE * 9 + field % SIZE + 1;
    }

    /** The fair prize after so many golds, a little rounded down. */
    static int prize(int golds) {
        double prize = STAKE;
        for (int i = 0; i < golds; i++) {
            int fields = SIZE * SIZE - i;
            prize *= (double) fields / (fields - CREEPERS);
        }
        return (int) Math.min(2000, prize);
    }

    private void draw() {
        for (int field = 0; field < SIZE * SIZE; field++) {
            if (open.contains(field)) {
                set(slot(field), creepers.contains(field) ? Material.CREEPER_HEAD : Material.GOLD_BLOCK, "Open");
            } else {
                set(slot(field), Material.STONE, isPlaying ? "Dig here" : " ");
            }
        }
        if (isPlaying) {
            set(CHEST, Material.CHEST, "Take " + prize(open.size()) + " diamonds",
                    ChatColor.GRAY + "The next gold makes " + prize(open.size() + 1));
        } else {
            set(CHEST, Material.LIME_CONCRETE, "Play for " + STAKE + " diamonds");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 1;
        int field = slot / 9 * SIZE + x;
        if (slot == CHEST) {
            if (isPlaying) {
                pay(player);
            } else if (Diamonds.take(player, STAKE)) {
                start();
            }
        } else if (isPlaying && x >= 0 && x < SIZE && open.add(field)) {
            if (creepers.contains(field)) {
                isPlaying = false;
                open.addAll(creepers);
                player.sendMessage(ChatColor.RED + "A creeper! The prize is gone.");
                player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.5f, 1);
            } else if (open.size() == SIZE * SIZE - CREEPERS) {
                pay(player);
            }
        }
        draw();
    }

    private void start() {
        isPlaying = true;
        open.clear();
        creepers.clear();
        while (creepers.size() < CREEPERS) {
            creepers.add(ThreadLocalRandom.current().nextInt(SIZE * SIZE));
        }
    }

    private void pay(Player player) {
        isPlaying = false;
        int prize = prize(open.size());
        Diamonds.give(player, prize);
        player.sendMessage(ChatColor.GREEN + "You take " + prize + " diamonds out of the mine.");
    }

    /** Whoever leaves takes the prize along. */
    @Override
    void close(Player player) {
        if (isPlaying) {
            pay(player);
        }
    }
}
