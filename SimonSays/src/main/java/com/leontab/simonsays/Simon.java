package com.leontab.simonsays;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Simon extends Menu {

    private static final int[] SLOTS = {10, 12, 14, 16};
    private static final Material[] DARK = {Material.RED_STAINED_GLASS, Material.BLUE_STAINED_GLASS,
            Material.GREEN_STAINED_GLASS, Material.YELLOW_STAINED_GLASS};
    private static final Material[] LIGHT = {Material.RED_WOOL, Material.BLUE_WOOL, Material.LIME_WOOL,
            Material.YELLOW_WOOL};
    private static final int STEP_TICKS = 12;

    final List<Integer> row = new ArrayList<>();
    private final JavaPlugin plugin;
    private final Player player;
    private final Record record;
    private int position;
    private boolean isShowing;
    private boolean finished;

    Simon(JavaPlugin plugin, Player player, Record record) {
        super(3, "Simon says");
        this.plugin = plugin;
        this.player = player;
        this.record = record;
        for (int color = 0; color < SLOTS.length; color++) {
            light(color, false);
        }
        nextRound();
    }

    private void light(int color, boolean on) {
        set(SLOTS[color], on ? LIGHT[color] : DARK[color], " ");
        if (on) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HARP, 1, 0.7f + color * 0.3f);
        }
    }

    private void nextRound() {
        row.add(ThreadLocalRandom.current().nextInt(SLOTS.length));
        position = 0;
        isShowing = true;
        show(0);
    }

    private void show(int index) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (finished) {
                return;
            }
            if (index == row.size()) {
                isShowing = false;
                return;
            }
            light(row.get(index), true);
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> light(row.get(index), false), STEP_TICKS - 4);
            show(index + 1);
        }, STEP_TICKS);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int color = IntStream.range(0, SLOTS.length).filter(i -> SLOTS[i] == slot).findFirst().orElse(-1);
        if (color < 0 || isShowing || finished) {
            return;
        }
        light(color, true);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> light(color, false), 4);
        if (row.get(position) != color) {
            finished = true;
            player.sendMessage(ChatColor.RED + "Wrong! " + ChatColor.YELLOW + "You repeated " + (row.size() - 1)
                    + " colors.");
            if (row.size() > 1) {
                record.add(player, row.size() - 1);
            }
        } else if (++position == row.size()) {
            nextRound();
        }
    }

    @Override
    void close(Player player) {
        finished = true;
    }
}
