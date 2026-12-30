package com.leontab.playtimerewards;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.Set;
import java.util.TreeMap;

public class PlaytimeRewardsPlugin extends JavaPlugin {

    private NamespacedKey dayKey;
    private NamespacedKey minutesKey;
    private final TreeMap<Integer, ItemStack> rewards = new TreeMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dayKey = new NamespacedKey(this, "day");
        minutesKey = new NamespacedKey(this, "minutes");
        ConfigurationSection section = getConfig().getConfigurationSection("rewards");
        for (String minutes : section == null ? Set.<String>of() : section.getKeys(false)) {
            ItemStack item = Items.parse(this, section.getString(minutes));
            if (item != null && minutes.matches("[1-9][0-9]{0,3}")) {
                rewards.put(Integer.parseInt(minutes), item);
            }
        }
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::addMinute),
                1200, 1200);
    }

    private int minutes(Player player) {
        PersistentDataContainer saved = player.getPersistentDataContainer();
        long day = saved.getOrDefault(dayKey, PersistentDataType.LONG, 0L);
        return day == LocalDate.now().toEpochDay() ? saved.getOrDefault(minutesKey, PersistentDataType.INTEGER, 0) : 0;
    }

    private void addMinute(Player player) {
        int minutes = minutes(player) + 1;
        player.getPersistentDataContainer().set(dayKey, PersistentDataType.LONG, LocalDate.now().toEpochDay());
        player.getPersistentDataContainer().set(minutesKey, PersistentDataType.INTEGER, minutes);
        ItemStack reward = rewards.get(minutes);
        if (reward != null) {
            Items.give(player, reward);
            player.sendMessage(ChatColor.GOLD + "You played " + minutes + " minutes today. Here is a present!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players get presents.");
            return true;
        }
        int minutes = minutes(player);
        player.sendMessage(ChatColor.GOLD + "You played " + minutes + " minutes today.");
        rewards.forEach((time, item) -> player.sendMessage((time <= minutes ? ChatColor.GREEN + "Done: "
                : ChatColor.GRAY + "Next: ") + time + " minutes, " + item.getAmount() + " "
                + item.getType().getKey().getKey().replace('_', ' ')));
        return true;
    }
}
