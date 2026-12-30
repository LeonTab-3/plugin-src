package com.leontab.balloons;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final int SIZE = 21;
    private static final int HEIGHT = 18;
    private static final List<Material> COLORS = List.of(Material.RED_WOOL, Material.LIME_WOOL,
            Material.LIGHT_BLUE_WOOL,
            Material.PINK_WOOL, Material.YELLOW_WOOL, Material.PURPLE_WOOL);

    private Location corner;
    private final Set<Block> balloons = new HashSet<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Balloons", "balloons", 2);
    }

    @Override
    void prepare() {
        corner = sky().add(-SIZE / 2, 0, 0);
        balloons.clear();
        floor = corner.getY() - 5;
        // Players stand here, and the balloons rise behind a fence
        change(corner.clone().add(0, 0, -6), SIZE, 1, 6, Material.OAK_PLANKS);
        change(corner.clone().add(0, 1, -1), SIZE, 1, 1, Material.OAK_FENCE);
        change(corner.clone().add(0, 1, -6), SIZE, 2, 1, Material.OAK_FENCE);
        for (int side = 0; side < 2; side++) {
            change(corner.clone().add(side * (SIZE - 1), 1, -5), 1, 2, 4, Material.OAK_FENCE);
        }
    }

    @Override
    Location spawnOf(Player player) {
        int number = Math.max(0, List.copyOf(points.keySet()).indexOf(player));
        return corner.clone().add(2.5 + number * 3 % (SIZE - 4), 1, -3);
    }

    @Override
    void equip(Player player) {
        ItemStack bow = new ItemStack(Material.BOW);
        bow.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
        ItemMeta meta = bow.getItemMeta();
        meta.setUnbreakable(true);
        bow.setItemMeta(meta);
        player.getInventory().addItem(bow, new ItemStack(Material.ARROW));
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Shoot the balloons! Gold counts more.");
    }

    void rise(int x, int z, Material type) {
        Block block = corner.getBlock().getRelative(x, 0, z);
        if (block.getType().isAir()) {
            change(block, type);
            balloons.add(block);
        }
    }

    @Override
    void tick() {
        // The highest first, so no balloon runs into another one
        List<Block> now = new ArrayList<>(balloons);
        now.sort(Comparator.comparingInt((Block block) -> -block.getY()));
        for (Block block : now) {
            Material type = block.getType();
            Block above = block.getRelative(BlockFace.UP);
            balloons.remove(block);
            change(block, Material.AIR);
            if (above.getY() < corner.getY() + HEIGHT && above.getType().isAir()) {
                change(above, type);
                balloons.add(above);
            }
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < 1 + (seconds < 60 ? 1 : 0); i++) {
            rise(random.nextInt(SIZE), random.nextInt(6, 16), random.nextInt(12) == 0 ? Material.GOLD_BLOCK
                    : COLORS.get(random.nextInt(COLORS.size())));
        }
    }

    @EventHandler
    public void onHit(ProjectileHitEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player player) || !points.containsKey(player)) {
            return;
        }
        Block block = event.getHitBlock();
        event.getEntity().remove();
        if (block != null && balloons.remove(block)) {
            int value = block.getType() == Material.GOLD_BLOCK ? 5 : 1;
            change(block, Material.AIR);
            block.getWorld().playSound(block.getLocation(), Sound.ENTITY_CHICKEN_EGG, 2, 1.6f);
            score(player, value, Math.max(1, plugin.getConfig().getInt("points-to-win", 25)));
        }
    }
}
