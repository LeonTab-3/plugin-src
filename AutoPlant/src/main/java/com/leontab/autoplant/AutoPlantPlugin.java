package com.leontab.autoplant;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.Set;

public class AutoPlantPlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> SEEDS = Map.of(Material.WHEAT_SEEDS, Material.WHEAT, Material.CARROT,
            Material.CARROTS, Material.POTATO, Material.POTATOES, Material.BEETROOT_SEEDS, Material.BEETROOTS);
    private static final Set<Material> SOIL = Set.of(Material.GRASS_BLOCK, Material.DIRT, Material.COARSE_DIRT,
            Material.PODZOL, Material.ROOTED_DIRT, Material.MOSS_BLOCK);

    private long delay;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        delay = Math.max(1, Math.min(290, getConfig().getLong("seconds", 20))) * 20;
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static boolean isSapling(Material material) {
        return material == Material.MANGROVE_PROPAGULE || material.name().endsWith("_SAPLING");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();
        Material type = item.getItemStack().getType();
        if (isSapling(type) || SEEDS.containsKey(type)) {
            getServer().getScheduler().runTaskLater(this, () -> plant(item), delay);
        }
    }

    /** Plants one piece. The rest keeps lying there. */
    static boolean plant(Item item) {
        Block block = item.getLocation().getBlock();
        Material type = item.getItemStack().getType();
        Material below = block.getRelative(BlockFace.DOWN).getType();
        // On farmland items lie a bit lower
        if (block.getType() == Material.FARMLAND) {
            below = block.getType();
            block = block.getRelative(BlockFace.UP);
        }
        boolean fits = isSapling(type) ? SOIL.contains(below) : below == Material.FARMLAND && SEEDS.containsKey(type);
        if (!item.isValid() || !fits || !block.getType().isAir()) {
            return false;
        }
        block.setType(SEEDS.getOrDefault(type, type));
        ItemStack rest = item.getItemStack();
        rest.setAmount(rest.getAmount() - 1);
        if (rest.getAmount() <= 0) {
            item.remove();
        } else {
            item.setItemStack(rest);
        }
        return true;
    }
}
