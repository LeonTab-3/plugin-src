package com.leontab.loginstreak;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.TreeMap;

public class LoginStreakPlugin extends JavaPlugin implements Listener {

    private final TreeMap<Integer, ItemStack> rewards = new TreeMap<>();
    private NamespacedKey dayKey;
    private NamespacedKey streakKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dayKey = new NamespacedKey(this, "day");
        streakKey = new NamespacedKey(this, "streak");
        ConfigurationSection section = getConfig().getConfigurationSection("rewards");
        if (section != null) {
            for (String day : section.getKeys(false)) {
                ItemStack item = Items.parse(this, section.getString(day));
                if (item != null && day.matches("[1-9][0-9]{0,4}")) {
                    rewards.put(Integer.parseInt(day), item);
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private int streakOf(Player player) {
        return player.getPersistentDataContainer().getOrDefault(streakKey, PersistentDataType.INTEGER, 0);
    }

    /** Counts the visit of a day. Returns the new number of days in a row, or 0 if it already was counted. */
    int count(Player player, long today) {
        long last = player.getPersistentDataContainer().getOrDefault(dayKey, PersistentDataType.LONG, 0L);
        if (today <= last) {
            return 0;
        }
        int streak = today == last + 1 ? streakOf(player) + 1 : 1;
        player.getPersistentDataContainer().set(dayKey, PersistentDataType.LONG, today);
        player.getPersistentDataContainer().set(streakKey, PersistentDataType.INTEGER, streak);
        return streak;
    }

    /** Days without an own reward get nothing, but after the last one every day counts. */
    ItemStack rewardFor(int streak) {
        return rewards.isEmpty() ? null : streak > rewards.lastKey() ? rewards.lastEntry().getValue()
                : rewards.get(streak);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        int streak = count(player, LocalDate.now().toEpochDay());
        ItemStack reward = streak == 0 ? null : rewardFor(streak);
        if (streak > 0) {
            player.sendMessage(ChatColor.GOLD + "Day " + streak + " in a row!");
        }
        if (reward != null) {
            Items.give(player, reward);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            Integer next = rewards.higherKey(streakOf(player));
            player.sendMessage(ChatColor.GOLD + "You were here " + streakOf(player) + " days in a row."
                    + (next == null ? "" : " The next reward comes on day " + next + "."));
        } else {
            sender.sendMessage("Only players come back every day.");
        }
        return true;
    }
}
