package com.leontab.capturetheflag;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

class Team {

    final String name;
    final ChatColor color;
    final Material banner;
    final List<Player> players = new ArrayList<>();
    Location flag; // Where the flag stands, or null if nobody set it
    Player thief; // Who carries the flag of this team, or null
    int captures;

    Team(String name, ChatColor color, Material banner) {
        this.name = name;
        this.color = color;
        this.banner = banner;
    }

    boolean isReady() {
        return flag != null && flag.isWorldLoaded();
    }

    void showFlag() {
        flag.getBlock().setType(banner);
    }

    void hideFlag() {
        flag.getBlock().setType(Material.AIR);
    }

    boolean isAtFlag(Location location) {
        return flag.getWorld().equals(location.getWorld())
                && flag.clone().add(0.5, 0, 0.5).distanceSquared(location) <= 2.25;
    }

    @Override
    public String toString() {
        return color + name + ChatColor.YELLOW;
    }
}
