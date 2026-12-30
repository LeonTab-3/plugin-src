package com.leontab.game2048;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Grid extends Menu {

    static final int SIZE = 4;
    // The steps from the last field of a row back to the first
    private static final Map<Integer, String> ARROWS = Map.of(16, "Up", 24, "Left", 26, "Right", 34, "Down");
    private static final Material[] LOOKS = {Material.WHITE_WOOL, Material.LIGHT_GRAY_WOOL, Material.YELLOW_WOOL,
            Material.ORANGE_WOOL, Material.PINK_WOOL, Material.RED_WOOL, Material.MAGENTA_WOOL, Material.PURPLE_WOOL,
            Material.LIGHT_BLUE_WOOL, Material.LIME_WOOL, Material.GOLD_BLOCK, Material.DIAMOND_BLOCK};

    int[] numbers = new int[SIZE * SIZE];
    private final Record record;
    private int points;
    private boolean finished;
    private boolean won;

    Grid(Record record) {
        super(4, "2048");
        this.record = record;
        ARROWS.forEach((slot, name) -> set(slot, Material.ARROW, name));
        addNumber();
        addNumber();
        draw();
    }

    private void addNumber() {
        List<Integer> free = IntStream.range(0, numbers.length).filter(i -> numbers[i] == 0).boxed().toList();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        numbers[free.get(random.nextInt(free.size()))] = random.nextInt(10) == 0 ? 4 : 2;
    }

    private void draw() {
        for (int i = 0; i < numbers.length; i++) {
            int slot = i / SIZE * 9 + i % SIZE;
            if (numbers[i] == 0) {
                set(slot, Material.BLACK_STAINED_GLASS_PANE, " ");
            } else {
                int power = Integer.numberOfTrailingZeros(numbers[i]);
                set(slot, LOOKS[Math.min(LOOKS.length, power) - 1], String.valueOf(numbers[i]));
                getInventory().getItem(slot).setAmount(Math.min(64, numbers[i]));
            }
        }
        set(8, Material.PAPER, "Points: " + points);
    }

    /** Pushes one row to its beginning. */
    static int[] push(int[] row) {
        int[] result = new int[row.length];
        int used = 0;
        boolean canJoin = false;
        for (int number : row) {
            if (number == 0) {
                continue;
            }
            if (canJoin && result[used - 1] == number) {
                result[used - 1] *= 2;
                canJoin = false; // A new number does not join again in the same move
            } else {
                result[used++] = number;
                canJoin = true;
            }
        }
        return result;
    }

    /** Returns the numbers after a move. The numbers of the grid stay as they are. */
    private int[] move(String way) {
        int[] result = new int[numbers.length];
        for (int line = 0; line < SIZE; line++) {
            int[] places = new int[SIZE];
            for (int i = 0; i < SIZE; i++) {
                places[i] = switch (way) {
                    case "Left" -> line * SIZE + i;
                    case "Right" -> line * SIZE + SIZE - 1 - i;
                    case "Up" -> i * SIZE + line;
                    default -> (SIZE - 1 - i) * SIZE + line;
                };
            }
            int[] pushed = push(IntStream.of(places).map(place -> numbers[place]).toArray());
            for (int i = 0; i < SIZE; i++) {
                result[places[i]] = pushed[i];
            }
        }
        return result;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        String way = ARROWS.get(slot);
        if (way == null || finished) {
            return;
        }
        int[] next = move(way);
        if (Arrays.equals(next, numbers)) {
            return;
        }
        // Every joined pair gives its new value
        points += joined(numbers, next);
        numbers = next;
        addNumber();
        draw();
        if (!won && IntStream.of(numbers).anyMatch(number -> number >= 2048)) {
            won = true;
            player.sendMessage(ChatColor.GREEN + "You reached 2048! You can go on.");
        }
        if (ARROWS.values().stream().allMatch(other -> Arrays.equals(move(other), numbers))) {
            finished = true;
            player.sendMessage(ChatColor.YELLOW + "No more moves. You have " + points + " points.");
            record.add(player, points);
        }
    }

    /** The game counts a number as what was needed to build it, so joining 4 and 4 gives 8 points. */
    static int joined(int[] before, int[] after) {
        return worth(after) - worth(before);
    }

    private static int worth(int[] numbers) {
        return IntStream.of(numbers).filter(number -> number > 0)
                .map(number -> number * (Integer.numberOfTrailingZeros(number) - 1)).sum();
    }
}
