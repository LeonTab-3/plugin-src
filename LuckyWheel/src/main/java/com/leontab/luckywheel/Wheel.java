package com.leontab.luckywheel;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

class Wheel extends Menu {

    private static final int MIDDLE = 13;

    private final JavaPlugin plugin;
    private final List<ItemStack> prizes;
    private int position;
    private boolean paid;

    Wheel(JavaPlugin plugin, Player player, List<ItemStack> prizes) {
        super(3, "Wheel of the day");
        this.plugin = plugin;
        this.prizes = prizes;
        position = ThreadLocalRandom.current().nextInt(prizes.size());
        for (int slot = 0; slot < 27; slot++) {
            set(slot, slot == 4 || slot == 22 ? Material.LIME_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE,
                    " ");
        }
        turn(player, 0);
    }

    private ItemStack prizeAt(int offset) {
        return prizes.get(Math.floorMod(position + offset, prizes.size()));
    }

    private void turn(Player player, int step) {
        for (int offset = -4; offset <= 4; offset++) {
            getInventory().setItem(MIDDLE + offset, prizeAt(offset));
        }
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1);
        if (step == 25) {
            pay(player);
            return;
        }
        // It gets slower and slower
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!paid) {
                position++;
                turn(player, step + 1);
            }
        }, 1 + step / 4);
    }

    private void pay(Player player) {
        if (!paid) {
            paid = true;
            Items.give(player, prizeAt(0));
            player.sendMessage(ChatColor.GREEN + "You win " + prizeAt(0).getAmount() + " "
                    + prizeAt(0).getType().getKey().getKey().replace('_', ' ') + "!");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        // Only watching
    }

    /** Nobody loses the prize by closing the menu too early. */
    @Override
    void close(Player player) {
        pay(player);
    }
}
