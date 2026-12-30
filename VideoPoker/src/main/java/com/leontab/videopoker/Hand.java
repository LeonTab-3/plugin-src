package com.leontab.videopoker;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

class Hand extends Menu {

    static final int BUTTON = 22;
    private static final int FIRST_CARD = 11;
    private static final String[] SUITS = {"hearts", "diamonds", "spades", "clubs"};
    private static final String[] VALUES = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "Jack", "Queen", "King",
            "Ace"};

    enum Rank {
        NOTHING(0), JACKS_OR_BETTER(1), TWO_PAIRS(2), THREE_OF_A_KIND(3), STRAIGHT(4), FLUSH(6), FULL_HOUSE(9),
        FOUR_OF_A_KIND(25), STRAIGHT_FLUSH(50), ROYAL_FLUSH(250);

        final int pays;

        Rank(int pays) {
            this.pays = pays;
        }
    }

    private final List<Integer> deck = new ArrayList<>();
    final int[] cards = new int[5]; // The suit times 13 plus the value
    private final boolean[] kept = new boolean[5];
    boolean isPlaying;

    Hand() {
        super(3, "Video poker");
        set(BUTTON, Material.LIME_CONCRETE, "Play for 1 diamond");
    }

    static Rank rank(int[] cards) {
        int[] counts = new int[13];
        for (int card : cards) {
            counts[card % 13]++;
        }
        int[] sorted = IntStream.of(cards).map(card -> card % 13).sorted().toArray();
        int most = IntStream.of(counts).max().orElse(0);
        long pairs = IntStream.of(counts).filter(count -> count == 2).count();
        boolean isFlush = IntStream.of(cards).map(card -> card / 13).distinct().count() == 1;
        boolean isLowStreet = Arrays.equals(sorted, new int[]{0, 1, 2, 3, 12}); // The ace also counts as a one
        boolean isStreet = most == 1 && (sorted[4] - sorted[0] == 4 || isLowStreet);
        if (isStreet && isFlush) {
            return sorted[0] == 8 ? Rank.ROYAL_FLUSH : Rank.STRAIGHT_FLUSH;
        } else if (most == 4) {
            return Rank.FOUR_OF_A_KIND;
        } else if (most == 3 && pairs == 1) {
            return Rank.FULL_HOUSE;
        } else if (isFlush) {
            return Rank.FLUSH;
        } else if (isStreet) {
            return Rank.STRAIGHT;
        } else if (most == 3) {
            return Rank.THREE_OF_A_KIND;
        } else if (pairs == 2) {
            return Rank.TWO_PAIRS;
        }
        return IntStream.range(9, 13).anyMatch(value -> counts[value] == 2) ? Rank.JACKS_OR_BETTER : Rank.NOTHING;
    }

    private void draw() {
        for (int i = 0; i < cards.length; i++) {
            boolean isRed = cards[i] / 13 < 2;
            set(FIRST_CARD + i, kept[i] ? Material.LIME_WOOL : isRed ? Material.RED_WOOL : Material.BLACK_WOOL,
                    VALUES[cards[i] % 13] + " of " + SUITS[cards[i] / 13],
                    isPlaying ? ChatColor.GRAY + (kept[i] ? "Stays" : "Click to keep it") : "");
        }
        set(BUTTON, isPlaying ? Material.YELLOW_CONCRETE : Material.LIME_CONCRETE,
                isPlaying ? "Exchange the others" : "Play for 1 diamond");
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int card = slot - FIRST_CARD;
        if (isPlaying && card >= 0 && card < cards.length) {
            kept[card] ^= true;
        } else if (isPlaying && slot == BUTTON) {
            finish(player);
        } else if (slot == BUTTON && Diamonds.take(player, 1)) {
            deck.clear();
            IntStream.range(0, 52).forEach(deck::add);
            Collections.shuffle(deck);
            Arrays.fill(kept, false);
            for (int i = 0; i < cards.length; i++) {
                cards[i] = deck.remove(deck.size() - 1);
            }
            isPlaying = true;
        } else {
            return;
        }
        draw();
    }

    private void finish(Player player) {
        for (int i = 0; i < cards.length; i++) {
            if (!kept[i]) {
                cards[i] = deck.remove(deck.size() - 1);
            }
        }
        isPlaying = false;
        Rank rank = rank(cards);
        Diamonds.give(player, rank.pays);
        String name = rank.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        player.sendMessage(rank == Rank.NOTHING ? ChatColor.RED + "Nothing this time."
                : ChatColor.GREEN + "You have " + name + " and get " + rank.pays + " diamonds.");
    }
}
