package com.leontab.adventcalendar;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;

class Calendar extends Menu {

    static final int DAYS = 24;

    private final JavaPlugin plugin;
    private final LocalDate today;
    private final NamespacedKey key;

    Calendar(JavaPlugin plugin, Player player, LocalDate today) {
        super(3, "Advent calendar " + today.getYear());
        this.plugin = plugin;
        this.today = today;
        key = new NamespacedKey(plugin, "year-" + today.getYear());
        for (int day = 1; day <= DAYS; day++) {
            draw(player, day);
        }
    }

    /** One bit for every door. */
    private int opened(Player player) {
        return player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    private boolean isOpen(Player player, int day) {
        return (opened(player) & 1 << day) != 0;
    }

    private void draw(Player player, int day) {
        boolean canOpen = today.getMonthValue() == 12 && day <= today.getDayOfMonth();
        set(day - 1, isOpen(player, day) ? Material.LIME_STAINED_GLASS_PANE : canOpen ? Material.CHEST
                : Material.RED_WOOL, "December " + day, ChatColor.GRAY + (isOpen(player, day) ? "Already open" : canOpen
                ? "Click to open" : "Not yet"));
        getInventory().getItem(day - 1).setAmount(day);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int day = slot + 1;
        if (day > DAYS || isOpen(player, day)) {
            return;
        }
        if (today.getMonthValue() != 12 || day > today.getDayOfMonth()) {
            player.sendMessage(ChatColor.RED + "This door stays closed until December " + day + ".");
            return;
        }
        player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, opened(player) | 1 << day);
        String text = plugin.getConfig().getString("presents." + day, plugin.getConfig().getString("presents.1",
                "COOKIE 8"));
        ItemStack item = Items.parse(plugin, text);
        if (item != null) {
            Items.give(player, item);
            player.sendMessage(ChatColor.GREEN + "Behind the door: " + item.getAmount() + " "
                    + item.getType().getKey().getKey().replace('_', ' '));
        }
        draw(player, day);
    }
}
