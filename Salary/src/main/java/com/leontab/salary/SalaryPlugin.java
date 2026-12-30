package com.leontab.salary;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SalaryPlugin extends JavaPlugin {

    private NamespacedKey key;
    private final Map<UUID, Location> last = new HashMap<>(); // Where the players looked a minute ago

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "minutes");
        getServer().getScheduler().runTaskTimer(this, this::everyMinute, 1200, 1200);
    }

    void everyMinute() {
        last.keySet().removeIf(id -> getServer().getPlayer(id) == null);
        for (Player player : getServer().getOnlinePlayers()) {
            Location now = player.getLocation();
            if (now.equals(last.put(player.getUniqueId(), now))) {
                continue;
            }
            int minutes = player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0) + 1;
            if (minutes >= Math.max(1, getConfig().getInt("minutes", 60))) {
                minutes = 0;
                pay(player);
            }
            player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, minutes);
        }
    }

    private void pay(Player player) {
        int salary = getConfig().getInt("everybody", 1);
        ConfigurationSection groups = getConfig().getConfigurationSection("groups");
        for (String group : groups == null ? Set.<String>of() : groups.getKeys(false)) {
            if (player.hasPermission("salary." + group)) {
                salary = Math.max(salary, groups.getInt(group));
            }
        }
        if (salary > 0) {
            Diamonds.give(player, salary);
            player.sendMessage(ChatColor.GREEN + "Here is your salary: " + salary + " diamonds.");
        }
    }
}
