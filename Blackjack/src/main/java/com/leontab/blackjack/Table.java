package com.leontab.blackjack;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

class Table extends Menu {

    private static final int TAKE = 30;
    private static final int STOP = 32;
    private static final String[] SUITS = {"hearts", "diamonds", "spades", "clubs"};

    private final List<Integer> deck = new ArrayList<>(); // 0 to 51
    private final Record record;
    private List<Integer> mine;
    private List<Integer> dealers;
    private boolean running;
    private int winsInARow;

    Table(Record record) {
        super(5, "Blackjack");
        this.record = record;
        deal();
    }

    private int draw() {
        if (deck.isEmpty()) {
            deck.addAll(IntStream.range(0, 52).boxed().toList());
            Collections.shuffle(deck);
        }
        return deck.remove(deck.size() - 1);
    }

    private void deal() {
        deck.clear();
        mine = new ArrayList<>(List.of(draw(), draw()));
        dealers = new ArrayList<>(List.of(draw(), draw()));
        running = true;
        show();
    }

    /** An ace counts 11, or 1 if it would be too much. */
    static int count(List<Integer> cards) {
        int sum = 0;
        int aces = 0;
        for (int card : cards) {
            int value = card % 13 + 1;
            sum += value == 1 ? 11 : Math.min(10, value);
            aces += value == 1 ? 1 : 0;
        }
        while (sum > 21 && aces-- > 0) {
            sum -= 10;
        }
        return sum;
    }

    private static String nameOf(int card) {
        String value = switch (card % 13) {
            case 0 -> "Ace";
            case 10 -> "Jack";
            case 11 -> "Queen";
            case 12 -> "King";
            default -> String.valueOf(card % 13 + 1);
        };
        return value + " of " + SUITS[card / 13];
    }

    private void show() {
        getInventory().clear();
        for (int i = 0; i < dealers.size() && i < 9; i++) {
            boolean hidden = running && i == 1;
            set(i, hidden ? Material.MAP : Material.PAPER, hidden ? "Hidden card" : nameOf(dealers.get(i)));
        }
        for (int i = 0; i < mine.size() && i < 9; i++) {
            set(9 + i, Material.PAPER, nameOf(mine.get(i)), ChatColor.GRAY + "You have " + count(mine));
        }
        if (running) {
            set(TAKE, Material.LIME_WOOL, "Take a card", ChatColor.GRAY + "You have " + count(mine));
            set(STOP, Material.RED_WOOL, "Stop");
        } else {
            set(TAKE, Material.EMERALD, "Play again");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (!running) {
            if (slot == TAKE) {
                deal();
            }
        } else if (slot == TAKE) {
            mine.add(draw());
            if (count(mine) > 21) {
                finish(player);
            }
            show();
        } else if (slot == STOP) {
            while (count(dealers) < 17) {
                dealers.add(draw());
            }
            finish(player);
            show();
        }
    }

    /** 1 means that the player wins, 0 that nobody does. */
    static int compare(int player, int dealer) {
        return player > 21 ? -1 : dealer > 21 ? 1 : Integer.compare(player, dealer);
    }

    private void finish(Player player) {
        running = false;
        int result = compare(count(mine), count(dealers));
        player.sendMessage((result > 0 ? ChatColor.GREEN + "You win" : result < 0 ? ChatColor.RED + "You lose"
                : ChatColor.YELLOW + "Nobody wins") + " with " + count(mine) + " to " + count(dealers) + ".");
        if (result > 0) {
            winsInARow++;
            record.add(player, winsInARow);
        } else if (result < 0) {
            winsInARow = 0;
        }
    }
}
