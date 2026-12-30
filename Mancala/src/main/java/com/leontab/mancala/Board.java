package com.leontab.mancala;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.stream.IntStream;

class Board extends Versus {

    private static final int STORE = 6;

    final int[] seeds = new int[14]; // 0 to 5 and the store 6 belong to the first player, the others to the second

    Board(Player one, Player two) {
        super(3, "Mancala", one, two,
                "Click one of your holes. The first player has the bottom row and the right store.");
        for (int hole = 0; hole < seeds.length; hole++) {
            seeds[hole] = hole % 7 == STORE ? 0 : 4;
        }
        draw();
    }

    static int slot(int hole) {
        if (hole % 7 == STORE) {
            return hole == STORE ? 16 : 9;
        }
        return hole < STORE ? 19 + hole : 13 - hole;
    }

    private void draw() {
        for (int hole = 0; hole < seeds.length; hole++) {
            boolean isStore = hole % 7 == STORE;
            Material material = isStore ? Material.CHEST
                    : seeds[hole] == 0 ? Material.GLASS_PANE : Material.WHEAT_SEEDS;
            set(slot(hole), material, seeds[hole] + " seeds", ChatColor.GRAY + players[hole / 7].getName());
            ItemStack item = getInventory().getItem(slot(hole));
            item.setAmount(Math.max(1, seeds[hole]));
            getInventory().setItem(slot(hole), item);
        }
    }

    @Override
    void move(int slot) {
        int hole = turn * 7;
        while (slot(hole) != slot) {
            hole++;
            if (hole % 7 == STORE) {
                return;
            }
        }
        if (seeds[hole] == 0) {
            return;
        }
        int store = turn * 7 + STORE;
        int hand = seeds[hole];
        seeds[hole] = 0;
        while (hand > 0) {
            hole = (hole + 1) % seeds.length;
            if (hole % 7 != STORE || hole == store) {
                seeds[hole]++;
                hand--;
            }
        }
        if (hole != store && hole / 7 == turn && seeds[hole] == 1 && seeds[12 - hole] > 0) {
            seeds[store] += 1 + seeds[12 - hole];
            seeds[hole] = 0;
            seeds[12 - hole] = 0;
        }
        if (row(0) == 0 || row(1) == 0) {
            finish();
        } else {
            draw();
            if (hole != store) {
                nextTurn();
            }
        }
    }

    private int row(int player) {
        return IntStream.range(player * 7, player * 7 + STORE).map(hole -> seeds[hole]).sum();
    }

    /** The rest belongs to the player on whose side it is. */
    private void finish() {
        for (int player = 0; player < 2; player++) {
            seeds[player * 7 + STORE] += row(player);
            Arrays.fill(seeds, player * 7, player * 7 + STORE, 0);
        }
        draw();
        int first = seeds[STORE];
        int second = seeds[7 + STORE];
        end(ChatColor.GREEN + (first == second ? "Nobody wins." : players[first > second ? 0 : 1].getName() + " wins!")
                + " " + first + " to " + second);
    }
}
