package com.leontab.cardgolf;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

class Cards extends Menu {

    static final int COLUMNS = 7;
    static final int ROWS = 5;
    static final int PILE = 46;
    static final int OPEN = 49;
    private static final String[] SUITS = {"Hearts", "Diamonds", "Clubs", "Spades"};
    private static final Material[] COLORS = {Material.RED_CONCRETE, Material.ORANGE_CONCRETE, Material.GREEN_CONCRETE,
            Material.BLACK_CONCRETE};
    private static final String[] VALUES = {"Ace", "2", "3", "4", "5", "6", "7", "8", "9", "10", "Jack", "Queen",
            "King"};

    final List<List<Integer>> columns = new ArrayList<>();
    final List<Integer> pile = new ArrayList<>();
    int open;
    int taken;
    boolean finished;
    private final Record record;

    Cards(Record record) {
        super(ROWS + 1, "Card golf");
        this.record = record;
        List<Integer> deck = new ArrayList<>(IntStream.range(0, 52).boxed().toList());
        Collections.shuffle(deck);
        for (int column = 0; column < COLUMNS; column++) {
            columns.add(new ArrayList<>(deck.subList(column * ROWS, (column + 1) * ROWS)));
        }
        pile.addAll(deck.subList(COLUMNS * ROWS, deck.size()));
        open = pile.remove(pile.size() - 1);
        draw();
    }

    static boolean fits(int card, int other) {
        int distance = Math.abs(card % 13 - other % 13);
        return distance == 1 || distance == 12;
    }

    private void show(int slot, int card) {
        set(slot, COLORS[card / 13], VALUES[card % 13] + " of " + SUITS[card / 13]);
        ItemStack item = getInventory().getItem(slot);
        item.setAmount(card % 13 + 1);
        getInventory().setItem(slot, item);
    }

    private void draw() {
        getInventory().clear();
        for (int column = 0; column < COLUMNS; column++) {
            for (int row = 0; row < columns.get(column).size(); row++) {
                show(row * 9 + column + 1, columns.get(column).get(row));
            }
        }
        show(OPEN, open);
        if (!pile.isEmpty()) {
            set(PILE, Material.PAPER, "New card", pile.size() + " left");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (finished) {
            return;
        }
        int column = slot % 9 - 1;
        if (slot == PILE && !pile.isEmpty()) {
            open = pile.remove(pile.size() - 1);
        } else if (slot < ROWS * 9 && column >= 0 && column < COLUMNS) {
            List<Integer> cards = columns.get(column);
            if (slot / 9 != cards.size() - 1 || !fits(cards.get(cards.size() - 1), open)) {
                return;
            }
            open = cards.remove(cards.size() - 1);
            taken++;
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1, 1);
        } else {
            return;
        }
        draw();
        boolean canGoOn = !pile.isEmpty() || columns.stream().anyMatch(cards -> !cards.isEmpty()
                && fits(cards.get(cards.size() - 1), open));
        if (taken == COLUMNS * ROWS || !canGoOn) {
            finished = true;
            player.sendMessage(taken == COLUMNS * ROWS ? ChatColor.GREEN + "You took all cards!"
                    : ChatColor.YELLOW + "Nothing fits any more. You took " + taken + " cards.");
            if (taken > 0) {
                record.add(player, taken);
            }
        }
    }
}
