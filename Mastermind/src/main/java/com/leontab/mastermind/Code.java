package com.leontab.mastermind;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

class Code extends Menu {

    static final int LENGTH = 4;
    private static final int TRIES = 10;
    private static final Material[] COLORS = {Material.RED_WOOL, Material.BLUE_WOOL, Material.LIME_WOOL,
            Material.YELLOW_WOOL, Material.ORANGE_WOOL, Material.PURPLE_WOOL};
    private static final int FIRST_COLOR = 46;

    int[] secret = ThreadLocalRandom.current().ints(LENGTH, 0, COLORS.length).toArray();
    private final Record record;
    private int[] guess = new int[LENGTH];
    private int typed;
    private int tries;
    private boolean finished;

    Code(Record record) {
        super(6, "Mastermind");
        this.record = record;
        for (int color = 0; color < COLORS.length; color++) {
            set(FIRST_COLOR + color, COLORS[color], "Choose");
        }
    }

    /** Returns the right places and the right colors at wrong places. */
    static int[] compare(int[] secret, int[] guess) {
        int[] left = new int[COLORS.length];
        int right = 0;
        int both = 0;
        for (int i = 0; i < LENGTH; i++) {
            left[secret[i]]++;
            right += secret[i] == guess[i] ? 1 : 0;
        }
        for (int color : guess) {
            if (left[color]-- > 0) {
                both++;
            }
        }
        return new int[]{right, both - right};
    }

    /** Two tries share a row: the first is on the left, the second on the right. */
    private int slotOf(int place) {
        return tries / 2 * 9 + tries % 2 * 5 + place;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int color = slot - FIRST_COLOR;
        if (finished || color < 0 || color >= COLORS.length) {
            return;
        }
        guess[typed] = color;
        set(slotOf(typed), COLORS[color], "Try " + (tries + 1));
        typed++;
        if (typed < LENGTH) {
            return;
        }
        int[] result = compare(secret, guess);
        String text = result[0] + " right, " + result[1] + " at a wrong place";
        for (int i = 0; i < LENGTH; i++) {
            set(slotOf(i), COLORS[guess[i]], "Try " + (tries + 1), ChatColor.YELLOW + text);
        }
        player.sendMessage(ChatColor.YELLOW + "Try " + (tries + 1) + ": " + text);
        typed = 0;
        tries++;
        if (result[0] == LENGTH) {
            finished = true;
            player.sendMessage(ChatColor.GREEN + "You cracked the code with " + tries + " tries!");
            record.add(player, tries);
        } else if (tries == TRIES) {
            finished = true;
            for (int i = 0; i < LENGTH; i++) {
                set(FIRST_COLOR + i, COLORS[secret[i]], "The code");
            }
            player.sendMessage(ChatColor.RED + "No more tries. The code is shown below.");
        }
    }
}
