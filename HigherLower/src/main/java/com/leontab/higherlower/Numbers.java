package com.leontab.higherlower;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

class Numbers extends Menu {

    private static final int MAX = 50;

    private final Record record;
    int number = MAX / 2;
    private int right;
    private boolean finished;

    Numbers(Record record) {
        super(3, "Higher or lower?");
        this.record = record;
        set(11, Material.RED_WOOL, "Lower");
        set(15, Material.LIME_WOOL, "Higher");
        show();
    }

    private void show() {
        set(13, Material.GOLD_NUGGET, number + " of " + MAX, ChatColor.GRAY + "Right answers: " + right);
        getInventory().getItem(13).setAmount(number);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot == 11 || slot == 15) {
            int next = ThreadLocalRandom.current().nextInt(1, MAX);
            // The same number twice would be unfair
            guess(player, slot == 15, next >= number ? next + 1 : next);
        }
    }

    void guess(Player player, boolean higher, int next) {
        if (finished) {
            return;
        }
        boolean isRight = higher == next > number;
        number = next;
        if (isRight) {
            right++;
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        } else {
            finished = true;
            player.sendMessage(ChatColor.RED + "It was " + next + ". " + ChatColor.YELLOW + "You were right " + right
                    + " times.");
            if (right > 0) {
                record.add(player, right);
            }
        }
        show();
    }
}
