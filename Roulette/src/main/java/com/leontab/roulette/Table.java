package com.leontab.roulette;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Table extends Menu {

    static final int RED = 45;
    static final int BLACK = 46;
    static final int EVEN = 47;
    static final int ODD = 48;
    static final int START = 53;
    private static final Set<Integer> REDS = Set.of(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36);
    private static final int MOST = 64; // On one field

    private final Map<Integer, Integer> bets = new HashMap<>(); // The slot and the diamonds

    Table() {
        super(6, "Roulette");
        draw();
    }

    private void draw() {
        for (int number = 0; number <= 36; number++) {
            Material material = number == 0 ? Material.LIME_WOOL
                    : REDS.contains(number) ? Material.RED_WOOL : Material.BLACK_WOOL;
            field(number, material, String.valueOf(number));
        }
        field(RED, Material.RED_CONCRETE, "Red");
        field(BLACK, Material.BLACK_CONCRETE, "Black");
        field(EVEN, Material.WHITE_CONCRETE, "Even");
        field(ODD, Material.YELLOW_CONCRETE, "Odd");
        set(START, Material.NETHER_STAR, "Let the ball roll");
    }

    private void field(int slot, Material material, String name) {
        int bet = bets.getOrDefault(slot, 0);
        set(slot, material, name, bet == 0 ? ChatColor.GRAY + "Click to bet a diamond"
                : ChatColor.AQUA + "You bet " + bet + " diamonds");
    }

    /** How often the bet is paid back, or 0 if it is lost. */
    static int pays(int field, int number) {
        boolean wins = switch (field) {
            case RED -> REDS.contains(number);
            case BLACK -> number != 0 && !REDS.contains(number);
            case EVEN -> number != 0 && number % 2 == 0;
            case ODD -> number % 2 == 1;
            default -> field == number;
        };
        return !wins ? 0 : field >= RED ? 2 : 36;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot <= 36 || slot >= RED && slot <= ODD) {
            if (bets.getOrDefault(slot, 0) < MOST && Diamonds.take(player, 1)) {
                bets.merge(slot, 1, Integer::sum);
                draw();
            }
        } else if (slot == START && !bets.isEmpty()) {
            roll(player, ThreadLocalRandom.current().nextInt(37));
        }
    }

    void roll(Player player, int number) {
        int prize = 0;
        for (Map.Entry<Integer, Integer> bet : bets.entrySet()) {
            prize += bet.getValue() * pays(bet.getKey(), number);
        }
        bets.clear();
        draw();
        Diamonds.give(player, prize);
        String color = number == 0 ? "" : REDS.contains(number) ? " red" : " black";
        player.sendMessage((prize > 0 ? ChatColor.GREEN : ChatColor.RED) + "It is " + number + color + ". You get "
                + prize + " diamonds.");
    }

    /** Bets without a game go back. */
    @Override
    void close(Player player) {
        int sum = bets.values().stream().mapToInt(Integer::intValue).sum();
        bets.clear();
        Diamonds.give(player, sum);
    }
}
