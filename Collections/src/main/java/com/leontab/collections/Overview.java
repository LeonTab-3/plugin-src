package com.leontab.collections;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

class Overview extends Menu {

    Overview(CollectionsPlugin plugin, Player player) {
        super(4, "Your collections");
        List<Integer> steps = plugin.getConfig().getIntegerList("steps");
        for (int i = 0; i < CollectionsPlugin.KINDS.size(); i++) {
            Material kind = CollectionsPlugin.KINDS.get(i);
            int amount = plugin.amountOf(player, kind);
            int step = plugin.stepsAt(amount);
            set(i, kind, kind.getKey().getKey().replace('_', ' '), ChatColor.GRAY + "Collected: " + amount,
                    ChatColor.GRAY + "Step " + step + " of " + steps.size(),
                    step < steps.size() ? ChatColor.YELLOW + "Next at " + steps.get(step) : ChatColor.GREEN
                    + "Complete!");
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        // Only to look at
    }
}
