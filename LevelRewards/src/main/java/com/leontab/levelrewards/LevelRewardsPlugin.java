package com.leontab.levelrewards;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.TreeMap;

public class LevelRewardsPlugin extends JavaPlugin implements Listener {

    private final TreeMap<Integer, ItemStack> rewards = new TreeMap<>();
    private NamespacedKey bestKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bestKey = new NamespacedKey(this, "best");
        ConfigurationSection section = getConfig().getConfigurationSection("rewards");
        if (section != null) {
            for (String level : section.getKeys(false)) {
                ItemStack item = Items.parse(this, section.getString(level));
                if (item != null && level.matches("[1-9][0-9]{0,4}")) {
                    rewards.put(Integer.parseInt(level), item);
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onLevel(PlayerLevelChangeEvent event) {
        Player player = event.getPlayer();
        int best = player.getPersistentDataContainer().getOrDefault(bestKey, PersistentDataType.INTEGER, 0);
        if (event.getNewLevel() <= best) {
            return;
        }
        player.getPersistentDataContainer().set(bestKey, PersistentDataType.INTEGER, event.getNewLevel());
        rewards.subMap(best + 1, event.getNewLevel() + 1).forEach((level, item) -> {
            Items.give(player, item);
            player.sendMessage(ChatColor.GOLD + "Level " + level + "! You get " + item.getAmount() + " "
                    + item.getType().getKey().getKey().replace('_', ' ') + ".");
        });
    }
}
