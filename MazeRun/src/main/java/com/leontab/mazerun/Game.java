package com.leontab.mazerun;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

class Game extends Match {

    private boolean[][] walls;
    private Location corner;

    Game(JavaPlugin plugin) {
        super(plugin, "Maze Run", "mazerun", 2);
    }

    /** True is a wall. Every field with two odd numbers is a room, and there is exactly one way between two rooms. */
    static boolean[][] generate(int rooms, Random random) {
        int size = rooms * 2 + 1;
        boolean[][] walls = new boolean[size][size];
        for (boolean[] row : walls) {
            Arrays.fill(row, true);
        }
        Deque<int[]> way = new ArrayDeque<>();
        way.push(new int[]{1, 1});
        walls[1][1] = false;
        while (!way.isEmpty()) {
            int[] room = way.peek();
            List<int[]> steps = new ArrayList<>(List.of(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1},
                    new int[]{0, -1}));
            Collections.shuffle(steps, random);
            boolean found = false;
            for (int[] step : steps) {
                int x = room[0] + step[0] * 2;
                int z = room[1] + step[1] * 2;
                if (x > 0 && z > 0 && x < size && z < size && walls[x][z]) {
                    walls[room[0] + step[0]][room[1] + step[1]] = false;
                    walls[x][z] = false;
                    way.push(new int[]{x, z});
                    found = true;
                    break;
                }
            }
            if (!found) {
                way.pop();
            }
        }
        return walls;
    }

    @Override
    void prepare() {
        int rooms = Math.max(5, Math.min(31, plugin.getConfig().getInt("size", 15))) | 1;
        walls = generate(rooms, new Random());
        corner = sky().add(-rooms, 0, -rooms);
        floor = corner.getY() - 5;
        change(corner, walls.length, 1, walls.length, Material.SMOOTH_STONE);
        for (int x = 0; x < walls.length; x++) {
            for (int z = 0; z < walls.length; z++) {
                if (walls[x][z]) {
                    change(corner.clone().add(x, 1, z), 1, 3, 1, Material.STONE_BRICKS);
                }
                // Nobody jumps over the walls
                change(corner.clone().add(x, 4, z).getBlock(), Material.GLASS);
            }
        }
        change(goal().getBlock(), Material.GOLD_BLOCK);
    }

    /** With an odd number of rooms there always is one in the middle. */
    Location goal() {
        return corner.clone().add(walls.length / 2, 0, walls.length / 2);
    }

    @Override
    Location spawnOf(Player player) {
        int number = List.copyOf(points.keySet()).indexOf(player) % 4;
        int far = walls.length - 2;
        return corner.clone().add((number % 2 == 0 ? 1 : far) + 0.5, 1, (number / 2 == 0 ? 1 : far) + 0.5);
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.YELLOW + "Find the gold block in the middle!");
    }

    @Override
    void tick() {
        for (Player player : List.copyOf(points.keySet())) {
            if (player.getLocation().subtract(0, 0.5, 0).getBlock().getLocation().equals(goal())) {
                finish(List.of(player));
                return;
            }
        }
    }
}
