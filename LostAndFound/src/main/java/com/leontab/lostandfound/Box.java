package com.leontab.lostandfound;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

class Box extends Menu {

    private final LostAndFoundPlugin plugin;

    Box(LostAndFoundPlugin plugin) {
        super(6, "Lost and found");
        this.plugin = plugin;
        draw();
    }

    private void draw() {
        for (int slot = 0; slot < LostAndFoundPlugin.SIZE; slot++) {
            getInventory().setItem(slot, slot < plugin.items.size() ? plugin.items.get(slot).clone() : null);
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        // Somebody else may have taken it while this menu was open
        ItemStack shown = getInventory().getItem(slot);
        if (shown != null && !shown.getType().isAir() && slot < plugin.items.size()
                && plugin.items.get(slot).equals(shown)) {
            if (player.getInventory().firstEmpty() < 0) {
                player.sendMessage(ChatColor.RED + "Your inventory is full.");
                return;
            }
            Items.give(player, plugin.items.remove(slot));
            plugin.save();
        }
        draw();
    }
}
