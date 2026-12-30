package com.leontab.scratchcards;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Card extends Menu {

    private static final Material[] PICTURES = {Material.APPLE, Material.GOLD_INGOT, Material.EMERALD,
            Material.NETHER_STAR};
    // Of 1000 cards. The rest wins nothing.
    private static final int[] CHANCES = {250, 90, 30, 6};
    private static final int FIELDS = 9;

    final int[] fields;
    private final Set<Integer> open = new HashSet<>();
    private final List<Integer> prizes;
    private final int winner;
    private boolean paid;

    Card(List<Integer> prizes, int winner) {
        super(3, "Scratch card");
        this.prizes = prizes;
        this.winner = winner;
        fields = create(winner);
        for (int field = 0; field < FIELDS; field++) {
            set(slotOf(field), Material.GRAY_DYE, "Scratch here");
        }
        for (int picture = 0; picture < PICTURES.length; picture++) {
            set(picture < 2 ? picture * 18 : 8 + (picture - 2) * 18, PICTURES[picture], "3 of these: "
                    + prizeOf(picture) + " diamonds");
        }
    }

    private static int slotOf(int field) {
        return field / 3 * 9 + field % 3 + 3;
    }

    private int prizeOf(int picture) {
        return picture < prizes.size() ? Math.max(0, Math.min(2000, prizes.get(picture))) : 0;
    }

    /** Returns the picture that wins, or -1. */
    static int choose() {
        int number = ThreadLocalRandom.current().nextInt(1000);
        for (int picture = 0; picture < CHANCES.length; picture++) {
            number -= CHANCES[picture];
            if (number < 0) {
                return picture;
            }
        }
        return -1;
    }

    /** The winning picture is there three times, all others at most twice. */
    static int[] create(int winner) {
        List<Integer> pictures = new ArrayList<>();
        for (int picture = 0; picture < PICTURES.length; picture++) {
            pictures.add(picture);
            pictures.add(picture);
        }
        if (winner >= 0) {
            pictures.add(winner);
        }
        while (pictures.size() < FIELDS) {
            pictures.add(-1);
        }
        Collections.shuffle(pictures);
        return pictures.stream().mapToInt(picture -> picture).toArray();
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int x = slot % 9 - 3;
        int field = slot / 9 * 3 + x;
        if (x < 0 || x > 2 || !open.add(field)) {
            return;
        }
        int picture = fields[field];
        set(slot, picture < 0 ? Material.BARRIER : PICTURES[picture], " ");
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 2);
        if (open.size() == FIELDS) {
            pay(player);
        }
    }

    /** Whoever closes the card early gets the prize too. */
    @Override
    void close(Player player) {
        pay(player);
    }

    private void pay(Player player) {
        if (paid) {
            return;
        }
        paid = true;
        if (winner < 0) {
            player.sendMessage(ChatColor.GRAY + "Nothing this time.");
        } else {
            Diamonds.give(player, prizeOf(winner));
            player.sendMessage(ChatColor.GREEN + "You win " + prizeOf(winner) + " diamonds!");
        }
    }
}
