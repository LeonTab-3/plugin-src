package com.leontab.blockstack;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

/** The menu is wider than high, so the pieces move from the left to the right. */
class Stack extends Menu {

    static final int LENGTH = 9;
    static final int LANES = 5;
    private static final int[][][] SHAPES = {{{0, 0}, {0, 1}}, {{0, 0}, {0, 1}, {0, 2}}, {{0, 0}, {0, 1}, {1, 0}},
            {{0, 0}, {0, 1}, {1, 0}, {1, 1}}, {{0, 0}, {0, 1}, {0, 2}, {1, 1}}, {{0, 0}}};
    private static final Material[] COLORS = {Material.RED_WOOL, Material.LIME_WOOL, Material.BLUE_WOOL,
            Material.YELLOW_WOOL, Material.PURPLE_WOOL, Material.ORANGE_WOOL};

    final Material[][] fields = new Material[LENGTH][LANES];
    private final Record record;
    private final BukkitTask task;
    private int[][] piece;
    private Material color;
    private int x;
    private int lane;
    private int points;
    private int ticks;
    private boolean finished;

    Stack(JavaPlugin plugin, Player player, Record record) {
        super(6, "Fill whole columns");
        this.record = record;
        set(46, Material.ARROW, "Up");
        set(48, Material.ARROW, "Down");
        set(50, Material.CLOCK, "Turn");
        set(52, Material.ANVIL, "Fall");
        start(ThreadLocalRandom.current().nextInt(SHAPES.length));
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            // Faster with more points
            if (++ticks % Math.max(4, 16 - points / 3) == 0) {
                step(player);
            }
        }, 1, 1);
    }

    void start(int shape) {
        piece = SHAPES[shape];
        color = COLORS[shape];
        x = 0;
        lane = 1;
        draw();
    }

    private boolean fits(int[][] shape, int toX, int toLane) {
        for (int[] part : shape) {
            int partX = toX + part[0];
            int partLane = toLane + part[1];
            if (partX < 0 || partX >= LENGTH || partLane < 0 || partLane >= LANES || fields[partX][partLane] != null) {
                return false;
            }
        }
        return true;
    }

    /** Turns the piece around and moves it back to the corner. */
    static int[][] turn(int[][] shape) {
        int max = Stream.of(shape).mapToInt(part -> part[1]).max().orElse(0);
        return Stream.of(shape).map(part -> new int[]{max - part[1], part[0]}).toArray(int[][]::new);
    }

    void step(Player player) {
        if (finished) {
            return;
        }
        if (fits(piece, x + 1, lane)) {
            x++;
            draw();
            return;
        }
        for (int[] part : piece) {
            fields[x + part[0]][lane + part[1]] = color;
        }
        int cleared = clear();
        if (cleared > 0) {
            points += cleared * cleared;
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        }
        start(ThreadLocalRandom.current().nextInt(SHAPES.length));
        if (!fits(piece, x, lane)) {
            finished = true;
            task.cancel();
            player.sendMessage(ChatColor.YELLOW + "Everything is full. You have " + points + " points.");
            if (points > 0) {
                record.add(player, points);
            }
        }
    }

    private int clear() {
        int cleared = 0;
        for (int column = LENGTH - 1; column >= 0; column--) {
            while (Stream.of(fields[column]).allMatch(Objects::nonNull)) {
                for (int other = column; other > 0; other--) {
                    fields[other] = fields[other - 1];
                }
                fields[0] = new Material[LANES];
                cleared++;
            }
        }
        return cleared;
    }

    private void draw() {
        for (int column = 0; column < LENGTH; column++) {
            for (int row = 0; row < LANES; row++) {
                Material material = fields[column][row];
                if (material == null) {
                    getInventory().setItem(row * 9 + column, null);
                } else {
                    set(row * 9 + column, material, "Points: " + points);
                }
            }
        }
        for (int[] part : piece) {
            set((lane + part[1]) * 9 + x + part[0], color, "Points: " + points);
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (finished) {
            return;
        }
        if (slot == 46 && fits(piece, x, lane - 1)) {
            lane--;
        } else if (slot == 48 && fits(piece, x, lane + 1)) {
            lane++;
        } else if (slot == 50 && fits(turn(piece), x, lane)) {
            piece = turn(piece);
        } else if (slot == 52) {
            while (fits(piece, x + 1, lane)) {
                x++;
            }
        }
        draw();
    }

    @Override
    void close(Player player) {
        finished = true;
        task.cancel();
    }
}
