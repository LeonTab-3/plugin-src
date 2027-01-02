package com.leontab.thebridge;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

class Game extends Match {

    private static final int LENGTH = 30; // From one island to the other
    private static final double DEEP = 8;

    private Location start;
    private final int[] goals = new int[2];

    Game(JavaPlugin plugin) {
        super(plugin, "The Bridge", "thebridge", 2);
    }

    @Override
    void prepare() {
        goals[0] = 0;
        goals[1] = 0;
        start = sky();
        floor = start.getY() - DEEP;
        for (int team = 0; team < 2; team++) {
            Location middle = start.clone().add(team * LENGTH, 0, 0);
            Material color = team == 0 ? Material.RED_CONCRETE : Material.BLUE_CONCRETE;
            change(middle.clone().add(-4, 0, -4), 9, 1, 9, color);
            // The hole is on the far side
            change(middle.clone().add(team == 0 ? -3 : 1, 0, -1), 3, 1, 3, Material.AIR);
        }
        change(start.clone().add(5, 0, 0), LENGTH - 9, 1, 1, Material.WHITE_CONCRETE);
    }

    /** 0 is red and 1 is blue. */
    int teamOf(Player player) {
        return numberOf(player) % 2;
    }

    @Override
    Location spawnOf(Player player) {
        int team = teamOf(player);
        Location place = start.clone().add(team == 0 ? 3.5 : LENGTH - 2.5, 1, 3.5);
        place.setYaw(team == 0 ? -90 : 90);
        return place;
    }

    @Override
    void equip(Player player) {
        boolean isRed = teamOf(player) == 0;
        player.getInventory().setItem(0, new ItemStack(Material.IRON_SWORD));
        player.getInventory().setItem(1, new ItemStack(Material.BOW));
        player.getInventory().setItem(2, new ItemStack(isRed ? Material.RED_TERRACOTTA : Material.BLUE_TERRACOTTA, 64));
        player.getInventory().setItem(3, new ItemStack(Material.IRON_PICKAXE));
        player.getInventory().setItem(8, new ItemStack(Material.ARROW, 8));
        player.getInventory().setHelmet(new ItemStack(isRed ? Material.RED_WOOL : Material.BLUE_WOOL));
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        int x = block.getX() - start.getBlockX();
        // Nobody closes a hole or breaks an island
        return x > 4 && x < LENGTH - 4 && Math.abs(block.getZ() - start.getBlockZ()) <= 4
                && Math.abs(block.getY() - start.getBlockY()) <= 4;
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return attacker != null && teamOf(attacker) != teamOf(victim);
    }

    /** Returns the team whose hole this is, or -1. */
    int holeAt(Location place) {
        double x = place.getX() - start.getX();
        if (Math.abs(place.getZ() - start.getZ() - 0.5) > 3) {
            return -1;
        }
        return x > -4 && x < 1 ? 0 : x > LENGTH && x < LENGTH + 5 ? 1 : -1;
    }

    @Override
    void fell(Player player) {
        int team = teamOf(player);
        int hole = holeAt(player.getLocation());
        super.fell(player);
        heal(player);
        if (hole >= 0 && hole != team) {
            goals[team]++;
            say(ChatColor.GOLD + player.getName() + " scored for " + (team == 0 ? "red" : "blue") + "! " + goals[0]
                    + ":" + goals[1]);
            if (goals[team] >= Math.max(1, plugin.getConfig().getInt("goals-to-win", 5))) {
                win(team);
                return;
            }
            points.keySet().forEach(other -> other.teleport(spawnOf(other)));
        }
        player.getInventory().clear();
        equip(player);
    }

    private void win(int team) {
        finish(points.keySet().stream().filter(player -> teamOf(player) == team).toList());
    }

    @Override
    void checkLast() {
        // Without an enemy the game is over
        if (isRunning() && points.keySet().stream().mapToInt(this::teamOf).distinct().count() <= 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    @Override
    void timeUp() {
        if (goals[0] == goals[1]) {
            finish(List.of());
        } else {
            win(goals[0] > goals[1] ? 0 : 1);
        }
    }
}
