package com.leontab.lavarising;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

class Game extends Match {

    private static final int HEIGHT = 24;

    private Location corner;
    private int players; // At the start, so the places stay the same when somebody leaves
    private int width;
    private int level;

    Game(JavaPlugin plugin) {
        super(plugin, "Lava Rising", "lavarising", 2);
    }

    @Override
    void prepare() {
        players = points.size();
        int radius = Math.max(4, Math.min(20, plugin.getConfig().getInt("radius", 10)));
        width = radius * 2 + 1;
        corner = sky().add(-radius, 0, -radius);
        corner.setY(Math.min(corner.getY(), corner.getWorld().getMaxHeight() - HEIGHT - 2));
        level = 0;
        floor = corner.getY() - 3;
        change(corner, width, 1, width, Material.OBSIDIAN);
        // Walls of glass keep the lava inside
        for (int side = 0; side < 2; side++) {
            change(corner.clone().add(side * (width + 1) - 1, 0, -1), 1, HEIGHT, width + 2, Material.GLASS);
            change(corner.clone().add(-1, 0, side * (width + 1) - 1), width + 2, HEIGHT, 1, Material.GLASS);
        }
    }

    @Override
    Location spawnOf(Player player) {
        double angle = Math.PI * 2 * numberOf(player) / Math.max(1, players);
        return corner.clone().add(width / 2.0 + Math.cos(angle) * 3, 1, width / 2.0 + Math.sin(angle) * 3);
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, new ItemStack(Material.COBBLESTONE, 32));
        player.getInventory().setItem(1, new ItemStack(Material.STONE_PICKAXE));
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        int x = block.getX() - corner.getBlockX();
        int y = block.getY() - corner.getBlockY();
        int z = block.getZ() - corner.getBlockZ();
        return x >= 0 && z >= 0 && x < width && z < width && y > 0 && y < HEIGHT;
    }

    /** Who climbs over the walls is out too. */
    @Override
    void fell(Player player) {
        out(player, player.getName() + " fell down.");
    }

    @Override
    void tick() {
        int pause = Math.max(1, plugin.getConfig().getInt("rise", 6));
        if (seconds % 20 == 0) {
            points.keySet().forEach(player -> player.getInventory().addItem(new ItemStack(Material.COBBLESTONE, 12)));
        }
        if (seconds % pause == 0 && level < HEIGHT - 1) {
            level++;
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    Block block = corner.getBlock().getRelative(x, level, z);
                    if (!block.getType().isSolid()) {
                        change(block, Material.LAVA);
                    }
                }
            }
        }
        for (Player player : List.copyOf(points.keySet())) {
            if (player.getLocation().getBlock().getType() == Material.LAVA) {
                out(player, player.getName() + " fell into the lava.");
            }
        }
    }
}
