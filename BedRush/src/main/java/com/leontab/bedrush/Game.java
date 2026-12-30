package com.leontab.bedrush;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private static final int DISTANCE = 30;

    private Location start;
    private final boolean[] hasBed = new boolean[2];
    private final Map<UUID, Integer> teams = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Bed Rush", "bedrush", 2);
    }

    @Override
    void prepare() {
        start = sky();
        floor = start.getY() - 15;
        teams.clear();
        int number = 0;
        for (Player player : points.keySet()) {
            teams.put(player.getUniqueId(), number++ % 2);
        }
        for (int team = 0; team < 2; team++) {
            hasBed[team] = true;
            change(start.clone().add(team * DISTANCE - 4, -1, -4), 9, 1, 9, Material.END_STONE);
            Block bed = bed(team);
            change(bed, team == 0 ? Material.RED_GLAZED_TERRACOTTA : Material.BLUE_GLAZED_TERRACOTTA);
            // A small house of wool around it
            for (BlockFace face : List.of(BlockFace.UP, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
                    BlockFace.WEST)) {
                change(bed.getRelative(face), wool(team));
            }
        }
        change(start.clone().add(DISTANCE / 2 - 1, -1, -1), 3, 1, 3, Material.OBSIDIAN);
    }

    Block bed(int team) {
        return start.getBlock().getRelative(team == 0 ? -3 : DISTANCE + 3, 0, 0);
    }

    private static Material wool(int team) {
        return team == 0 ? Material.RED_WOOL : Material.BLUE_WOOL;
    }

    private static String name(int team) {
        return team == 0 ? "red" : "blue";
    }

    int teamOf(Player player) {
        return teams.getOrDefault(player.getUniqueId(), 0);
    }

    @Override
    Location spawnOf(Player player) {
        Location place = start.clone().add(teamOf(player) * DISTANCE + 0.5, 0, 0.5);
        place.setYaw(teamOf(player) == 0 ? -90 : 90);
        return place;
    }

    @Override
    void equip(Player player) {
        player.getInventory().addItem(new ItemStack(Material.STONE_SWORD), new ItemStack(Material.WOODEN_PICKAXE),
                new ItemStack(Material.SHEARS), new ItemStack(wool(teamOf(player)), 32));
        player.sendMessage(ChatColor.YELLOW + "You are " + name(teamOf(player)) + ". Protect your bed!");
    }

    @Override
    void tick() {
        if (seconds % 5 == 0) {
            for (Player player : points.keySet()) {
                Material wool = wool(teamOf(player));
                if (!player.getInventory().containsAtLeast(new ItemStack(wool), 64)) {
                    player.getInventory().addItem(new ItemStack(wool, 4));
                }
            }
        }
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        int other = 1 - teamOf(player);
        if (block.equals(bed(1 - other))) {
            return false; // The own bed
        }
        if (block.equals(bed(other)) && hasBed[other] && !block.getType().name().endsWith("_WOOL")) {
            hasBed[other] = false;
            say(ChatColor.RED + player.getName() + " destroyed the bed of " + name(other) + "!");
            return true;
        }
        return block.getType().name().endsWith("_WOOL") && Math.abs(block.getY() - start.getY()) < 12;
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return attacker == null || teamOf(victim) != teamOf(attacker);
    }

    @Override
    void fell(Player player) {
        if (hasBed[teamOf(player)]) {
            heal(player);
            super.fell(player);
        } else {
            lose(player);
        }
    }

    @Override
    void died(Player victim, Player killer) {
        if (!hasBed[teamOf(victim)]) {
            lose(victim);
        }
    }

    private void lose(Player player) {
        out(player, player.getName() + " is out.");
        if (isRunning() && points.keySet().stream().mapToInt(this::teamOf).distinct().count() == 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    @Override
    void checkLast() {
        // Somebody who leaves ends the game too, if no enemy is left
        if (isRunning() && points.keySet().stream().mapToInt(this::teamOf).distinct().count() <= 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    @Override
    void timeUp() {
        finish(hasBed[0] == hasBed[1] ? List.of()
                : points.keySet().stream().filter(player -> hasBed[teamOf(player)]).toList());
    }
}
