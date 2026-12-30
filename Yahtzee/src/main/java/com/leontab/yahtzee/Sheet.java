package com.leontab.yahtzee;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Sheet extends Menu {

    static final int THROW = 8;
    private static final int FIRST_ROW = 18; // Slot of the first of the 13 rows
    private static final String[] NAMES = {"Ones", "Twos", "Threes", "Fours", "Fives", "Sixes", "Three of a kind",
            "Four of a kind", "Full house", "Small street", "Large street", "Yahtzee", "Chance"};

    final int[] dice = new int[5];
    private final boolean[] kept = new boolean[5];
    private final int[] rows = new int[NAMES.length]; // -1 is still free
    private final Record record;
    private int throwsLeft;
    private int total;

    Sheet(Record record) {
        super(5, "Yahtzee");
        this.record = record;
        Arrays.fill(rows, -1);
        newTurn();
    }

    private void newTurn() {
        Arrays.fill(kept, false);
        throwsLeft = 3;
        throwDice();
    }

    private void throwDice() {
        for (int i = 0; i < dice.length; i++) {
            if (!kept[i]) {
                dice[i] = ThreadLocalRandom.current().nextInt(6) + 1;
            }
        }
        throwsLeft--;
        draw();
    }

    void draw() {
        for (int i = 0; i < dice.length; i++) {
            set(i + 1, kept[i] ? Material.LIME_CONCRETE : Material.WHITE_CONCRETE, String.valueOf(dice[i]),
                    ChatColor.GRAY + (kept[i] ? "Stays" : "Click to keep it"));
            ItemStack die = getInventory().getItem(i + 1);
            die.setAmount(dice[i]);
            getInventory().setItem(i + 1, die);
        }
        set(THROW, throwsLeft > 0 ? Material.HOPPER : Material.BARRIER, "Throw again: " + throwsLeft + " left",
                ChatColor.GRAY + "Total: " + total);
        for (int row = 0; row < rows.length; row++) {
            boolean isFree = rows[row] < 0;
            set(FIRST_ROW + row, isFree ? Material.PAPER : Material.FILLED_MAP, NAMES[row] + ": "
                    + (isFree ? "?" : rows[row]), isFree ? ChatColor.GRAY + "Now worth " + score(row, dice) : "");
        }
    }

    static int score(int row, int[] dice) {
        int[] counts = new int[7];
        for (int die : dice) {
            counts[die]++;
        }
        int most = IntStream.of(counts).max().orElse(0);
        int sum = IntStream.of(dice).sum();
        int street = 0;
        int longest = 0;
        for (int number = 1; number <= 6; number++) {
            street = counts[number] > 0 ? street + 1 : 0;
            longest = Math.max(longest, street);
        }
        return switch (row) {
            case 6 -> most >= 3 ? sum : 0;
            case 7 -> most >= 4 ? sum : 0;
            case 8 -> most == 3 && IntStream.of(counts).anyMatch(count -> count == 2) ? 25 : 0;
            case 9 -> longest >= 4 ? 30 : 0;
            case 10 -> longest == 5 ? 40 : 0;
            case 11 -> most == 5 ? 50 : 0;
            case 12 -> sum;
            default -> counts[row + 1] * (row + 1);
        };
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int row = slot - FIRST_ROW;
        if (slot >= 1 && slot <= dice.length) {
            kept[slot - 1] ^= true;
            draw();
        } else if (slot == THROW && throwsLeft > 0) {
            throwDice();
        } else if (row >= 0 && row < rows.length && rows[row] < 0) {
            rows[row] = score(row, dice);
            total += rows[row];
            if (IntStream.of(rows).allMatch(points -> points >= 0)) {
                throwsLeft = 0;
                draw();
                player.sendMessage(ChatColor.GREEN + "Your sheet is full: " + total + " points.");
                record.add(player, total);
            } else {
                newTurn();
            }
        }
    }
}
