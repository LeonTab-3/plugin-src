package com.leontab.eggincubator;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Item;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class EggIncubatorPlugin extends JavaPlugin {

    private static final Set<Material> WARM = Set.of(Material.CAMPFIRE, Material.SOUL_CAMPFIRE, Material.MAGMA_BLOCK,
            Material.LAVA);

    // Brown and blue eggs exist since 1.21.5
    private static final Set<String> EGGS = Set.of("EGG", "BROWN_EGG", "BLUE_EGG");
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "warm");
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getWorlds().forEach(this::warm), 100, 100);
    }

    private void warm(World world) {
        int needed = Math.max(5, getConfig().getInt("seconds", 180));
        for (Item item : world.getEntitiesByClass(Item.class)) {
            if (!EGGS.contains(item.getItemStack().getType().name())) {
                continue;
            }
            Block hay = item.getLocation().subtract(0, 0.3, 0).getBlock();
            if (hay.getType() != Material.HAY_BLOCK || !WARM.contains(hay.getRelative(BlockFace.DOWN).getType())) {
                continue;
            }
            int seconds = item.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0) + 5;
            if (seconds >= needed) {
                hatch(item);
            } else {
                item.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, seconds);
                item.setPickupDelay(10); // Hoppers and chickens leave the nest alone for a moment
            }
        }
    }

    private void hatch(Item item) {
        int eggs = item.getItemStack().getAmount();
        item.remove();
        for (int i = 0; i < eggs; i++) {
            if (ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("chance", 80)) {
                item.getWorld().spawn(item.getLocation(), Chicken.class).setBaby();
            }
        }
        item.getWorld().playSound(item.getLocation(), Sound.ENTITY_CHICKEN_EGG, 1, 1.5f);
    }
}
