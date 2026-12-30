package com.leontab.towerrace;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private Location start;
    private final Map<UUID, Location> platforms = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Tower Race", "towerrace", 2);
    }

    @Override
    void prepare() {
        start = sky();
        start.setY(Math.min(start.getY(), start.getWorld().getMaxHeight() - height() - 5));
        platforms.clear();
        int number = 0;
        for (Player player : points.keySet()) {
            Location platform = start.clone().add(number % 5 * 8, 0, number / 5 * 8);
            number++;
            change(platform.clone().add(-1, 0, -1), 3, 1, 3, Material.POLISHED_ANDESITE);
            platforms.put(player.getUniqueId(), platform);
        }
        floor = start.getY() - 3;
    }

    private int height() {
        return Math.max(5, Math.min(60, plugin.getConfig().getInt("height", 30)));
    }

    @Override
    Location spawnOf(Player player) {
        return platforms.get(player.getUniqueId()).clone().add(0.5, 1, 0.5);
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, new ItemStack(Material.OAK_PLANKS, 64));
        player.getInventory().setItem(1, new ItemStack(Material.SNOWBALL, 16));
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        Location own = platforms.get(player.getUniqueId());
        return Math.abs(block.getX() - own.getBlockX()) <= 3 && Math.abs(block.getZ() - own.getBlockZ()) <= 3
                && block.getY() > own.getBlockY() && block.getY() <= own.getBlockY() + height();
    }

    @Override
    void tick() {
        for (Player player : List.copyOf(points.keySet())) {
            Location feet = player.getLocation();
            int climbed = Math.max(0, feet.getBlockY() - start.getBlockY() - 1);
            // Jumping does not count
            if (feet.clone().subtract(0, 0.1, 0).getBlock().getType().isSolid()) {
                points.merge(player, climbed, Math::max);
                if (climbed >= height()) {
                    finish(List.of(player));
                    return;
                }
            }
            if (!player.getInventory().contains(Material.OAK_PLANKS)) {
                player.getInventory().addItem(new ItemStack(Material.OAK_PLANKS, 32));
            }
        }
    }
}
