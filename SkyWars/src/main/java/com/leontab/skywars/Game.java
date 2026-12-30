package com.leontab.skywars;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final List<ItemStack> LOOT = List.of(new ItemStack(Material.STONE_SWORD),
            new ItemStack(Material.IRON_SWORD), new ItemStack(Material.BOW), new ItemStack(Material.ARROW, 12),
            new ItemStack(Material.OAK_PLANKS, 32), new ItemStack(Material.COBBLESTONE, 32),
            new ItemStack(Material.IRON_CHESTPLATE), new ItemStack(Material.CHAINMAIL_LEGGINGS),
            new ItemStack(Material.IRON_HELMET), new ItemStack(Material.LEATHER_BOOTS),
            new ItemStack(Material.COOKED_BEEF, 6), new ItemStack(Material.SNOWBALL, 16),
            new ItemStack(Material.STONE_PICKAXE), new ItemStack(Material.WATER_BUCKET));
    private static final List<ItemStack> GOOD_LOOT = List.of(new ItemStack(Material.DIAMOND_SWORD),
            new ItemStack(Material.DIAMOND_CHESTPLATE), new ItemStack(Material.GOLDEN_APPLE, 2),
            new ItemStack(Material.ENDER_PEARL, 2), new ItemStack(Material.DIAMOND_BOOTS),
            new ItemStack(Material.CROSSBOW), new ItemStack(Material.ARROW, 16), new ItemStack(Material.TNT, 4),
            new ItemStack(Material.FLINT_AND_STEEL), new ItemStack(Material.SHIELD));

    private final Map<UUID, Location> islands = new HashMap<>();
    private Location center;

    Game(JavaPlugin plugin) {
        super(plugin, "SkyWars", "skywars", 2);
    }

    @Override
    void prepare() {
        islands.clear();
        center = sky();
        floor = center.getY() - 25;
        island(center, 5, 3, GOOD_LOOT);
        int number = 0;
        double distance = Math.max(18, points.size() * 12 / Math.PI / 2 + 8);
        for (Player player : points.keySet()) {
            double angle = Math.PI * 2 * number++ / points.size();
            Location place = center.clone().add(Math.round(Math.cos(angle) * distance), 0,
                    Math.round(Math.sin(angle) * distance));
            island(place, 3, 2, LOOT);
            islands.put(player.getUniqueId(), place);
        }
    }

    private void island(Location middle, int radius, int chests, List<ItemStack> loot) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius + 1) {
                    change(middle.clone().add(x, 0, z).getBlock(), Material.GRASS_BLOCK);
                    change(middle.clone().add(x, -1, z).getBlock(), Material.DIRT);
                }
            }
        }
        for (int i = 0; i < chests; i++) {
            Block block = middle.clone().add(i * 2 - chests + 1, 1, -radius + 1).getBlock();
            change(block, Material.CHEST);
            if (block.getState() instanceof Container chest) {
                fill(chest.getInventory(), loot);
            }
        }
    }

    static void fill(Inventory chest, List<ItemStack> loot) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<ItemStack> mixed = new ArrayList<>(loot);
        Collections.shuffle(mixed);
        for (ItemStack item : mixed.subList(0, Math.min(6, mixed.size()))) {
            chest.setItem(random.nextInt(chest.getSize()), item.clone());
        }
    }

    @Override
    Location spawnOf(Player player) {
        return islands.get(player.getUniqueId()).clone().add(0.5, 1, 0.5);
    }

    @Override
    void equip(Player player) {
        player.getInventory().addItem(new ItemStack(Material.WOODEN_PICKAXE), new ItemStack(Material.OAK_PLANKS, 16));
    }

    @Override
    boolean allowsItems() {
        return true;
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        return block.getLocation().distance(center) < 100;
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        // Some time to look into the chests
        return plugin.getConfig().getInt("seconds", 900) - seconds > 10;
    }

    @Override
    void died(Player victim, Player killer) {
        out(victim, killer == null ? victim.getName() + " died." : killer.getName() + " killed " + victim.getName()
                + ".");
    }

    @Override
    void fell(Player player) {
        out(player, player.getName() + " fell down.");
    }

    @Override
    void timeUp() {
        finish(List.of());
    }
}
