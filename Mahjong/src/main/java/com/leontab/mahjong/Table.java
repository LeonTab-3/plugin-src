package com.leontab.mahjong;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

class Table extends Menu {

    static final int WIDTH = 9;
    static final int TILES = 54;
    private static final List<Material> KINDS = List.of(Material.RED_WOOL, Material.BLUE_WOOL, Material.LIME_WOOL,
            Material.YELLOW_WOOL, Material.DIAMOND, Material.EMERALD, Material.GOLD_INGOT, Material.REDSTONE,
            Material.POPPY, Material.DANDELION, Material.APPLE, Material.BONE, Material.FEATHER, Material.EGG);

    final Material[] tiles = new Material[TILES];
    int chosen = -1;

    Table() {
        super(TILES / WIDTH, "Mahjong");
        deal();
        draw();
    }

    /** Takes away free pairs from a full table, so there is at least one way to solve it. */
    private void deal() {
        List<Material> pairs = new ArrayList<>();
        for (int i = 0; i < TILES / 2; i++) {
            pairs.add(KINDS.get(i % KINDS.size()));
        }
        Collections.shuffle(pairs);
        boolean[] full = new boolean[TILES];
        Arrays.fill(full, true);
        for (Material kind : pairs) {
            List<Integer> free = new ArrayList<>();
            for (int slot = 0; slot < TILES; slot++) {
                if (full[slot] && (slot % WIDTH == 0 || !full[slot - 1] || slot % WIDTH == WIDTH - 1
                        || !full[slot + 1])) {
                    free.add(slot);
                }
            }
            Collections.shuffle(free);
            for (int slot : free.subList(0, 2)) {
                tiles[slot] = kind;
                full[slot] = false;
            }
        }
    }

    boolean isFree(int slot) {
        return tiles[slot] != null && (slot % WIDTH == 0 || tiles[slot - 1] == null || slot % WIDTH == WIDTH - 1
                || tiles[slot + 1] == null);
    }

    boolean canMove() {
        Set<Material> seen = new HashSet<>();
        return IntStream.range(0, TILES).filter(this::isFree).anyMatch(slot -> !seen.add(tiles[slot]));
    }

    private void draw() {
        for (int slot = 0; slot < TILES; slot++) {
            if (tiles[slot] == null) {
                getInventory().setItem(slot, null);
            } else if (slot == chosen) {
                set(slot, Material.NETHER_STAR, "Chosen");
            } else {
                set(slot, tiles[slot], isFree(slot) ? "Free" : "Blocked");
            }
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (!isFree(slot)) {
            return;
        }
        if (chosen == slot) {
            chosen = -1;
        } else if (chosen < 0 || tiles[chosen] != tiles[slot]) {
            chosen = slot;
        } else {
            tiles[chosen] = null;
            tiles[slot] = null;
            chosen = -1;
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
            if (Stream.of(tiles).allMatch(Objects::isNull)) {
                player.sendMessage(ChatColor.GREEN + "The table is empty. Well done!");
            } else if (!canMove()) {
                player.sendMessage(ChatColor.RED + "There is no pair left. Try again with /mahjong.");
            }
        }
        draw();
    }
}
