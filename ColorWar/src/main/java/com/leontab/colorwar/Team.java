package com.leontab.colorwar;

import org.bukkit.ChatColor;
import org.bukkit.Material;

enum Team {
    RED(Material.RED_CONCRETE, ChatColor.RED, "Red"),
    BLUE(Material.BLUE_CONCRETE, ChatColor.BLUE, "Blue");

    final Material floor;
    final ChatColor color;
    final String title;

    Team(Material floor, ChatColor color, String title) {
        this.floor = floor;
        this.color = color;
        this.title = title;
    }
}
