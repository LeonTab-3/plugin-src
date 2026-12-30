package com.leontab.basketball;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final int SIZE = 25;

    private Location corner;
    private Block basket;

    Game(JavaPlugin plugin) {
        super(plugin, "Basketball", "basketball", 2);
    }

    @Override
    void prepare() {
        corner = sky().add(-SIZE / 2, 0, 0);
        floor = corner.getY() - 5;
        change(corner, SIZE, 1, SIZE, Material.ORANGE_TERRACOTTA);
        for (int side = 0; side < 2; side++) {
            change(corner.clone().add(side * (SIZE + 1) - 1, 1, -1), 1, 3, SIZE + 2, Material.GLASS);
            change(corner.clone().add(-1, 1, side * (SIZE + 1) - 1), SIZE + 2, 3, 1, Material.GLASS);
        }
        basket = null;
        moveBasket(SIZE / 2);
    }

    void moveBasket(int x) {
        if (basket != null) {
            change(basket, Material.AIR);
            change(basket.getRelative(-1, 0, 1).getLocation(), 3, 3, 1, Material.AIR);
        }
        basket = corner.getBlock().getRelative(x, 5, SIZE - 3);
        change(basket.getRelative(-1, 0, 1).getLocation(), 3, 3, 1, Material.WHITE_CONCRETE);
        change(basket, Material.HOPPER);
    }

    @Override
    Location spawnOf(Player player) {
        int number = Math.max(0, List.copyOf(points.keySet()).indexOf(player));
        return corner.clone().add(3.5 + number * 4 % (SIZE - 6), 1, 4.5);
    }

    @Override
    void equip(Player player) {
        player.getInventory().addItem(new ItemStack(Material.SNOWBALL, 3));
        player.sendMessage(ChatColor.GOLD + "Hit the basket! Far away counts more.");
    }

    @Override
    void tick() {
        for (Player player : points.keySet()) {
            if (!player.getInventory().containsAtLeast(new ItemStack(Material.SNOWBALL), 3)) {
                player.getInventory().addItem(new ItemStack(Material.SNOWBALL));
            }
        }
        if (seconds % Math.max(3, plugin.getConfig().getInt("move-seconds", 15)) == 0) {
            moveBasket(ThreadLocalRandom.current().nextInt(3, SIZE - 3));
        }
    }

    static int value(double distance) {
        return distance > 16 ? 3 : distance > 10 ? 2 : 1;
    }

    @EventHandler
    public void onHit(ProjectileHitEvent event) {
        if (event.getEntity().getShooter() instanceof Player player && points.containsKey(player)
                && event.getHitBlock() != null && event.getHitBlock().equals(basket)) {
            Location place = player.getLocation();
            double distance = Math.hypot(place.getX() - basket.getX() - 0.5, place.getZ() - basket.getZ() - 0.5);
            score(player, value(distance), Math.max(1, plugin.getConfig().getInt("points-to-win", 30)));
        }
    }
}
