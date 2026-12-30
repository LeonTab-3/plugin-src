package com.leontab.achievements;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

class Overview extends Menu {

    Overview(AchievementsPlugin plugin, Player player) {
        super(3, "Achievements");
        int slot = 10;
        for (AchievementsPlugin.Goal goal : AchievementsPlugin.Goal.values()) {
            int count = plugin.count(player, goal);
            List<Integer> levels = plugin.levels(goal);
            int done = (int) levels.stream().filter(level -> level <= count).count();
            String name = goal.path().substring(0, 1).toUpperCase(Locale.ROOT) + goal.path().substring(1);
            set(slot++, goal.icon, name + ": " + count, ChatColor.YELLOW + "★".repeat(done) + ChatColor.GRAY
                    + "★".repeat(levels.size() - done), done == levels.size() ? ChatColor.GREEN + "Everything done"
                    : ChatColor.GRAY + "Next level at " + levels.get(done));
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        // Only to look at
    }
}
