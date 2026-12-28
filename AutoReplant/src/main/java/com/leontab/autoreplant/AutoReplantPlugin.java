package com.leontab.autoreplant;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

/** Plants a harvested crop again and takes one seed from the inventory for it. */
public class AutoReplantPlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> SEEDS = Map.of(
            Material.WHEAT, Material.WHEAT_SEEDS,
            Material.CARROTS, Material.CARROT,
            Material.POTATOES, Material.POTATO,
            Material.BEETROOTS, Material.BEETROOT_SEEDS,
            Material.NETHER_WART, Material.NETHER_WART);

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Runs last, so nothing is replanted when another plugin protects the field
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHarvest(BlockBreakEvent event) {
        Block block = event.getBlock();
        Player player = event.getPlayer();
        Material crop = block.getType();
        Material seed = SEEDS.get(crop);
        // Sneaking players want to remove the field
        if (seed == null || player.isSneaking() || !(block.getBlockData() instanceof Ageable ripe)
                || ripe.getAge() < ripe.getMaximumAge()) {
            return;
        }
        BlockData young = ripe.clone();
        ((Ageable) young).setAge(0);
        // One tick later the crop is gone and its items have dropped
        getServer().getScheduler().runTask(this, () -> {
            if (block.getType().isAir() && canGrow(block, crop) && takeSeed(player, seed)) {
                block.setBlockData(young);
            }
        });
    }

    private static boolean canGrow(Block block, Material crop) {
        Material ground = block.getRelative(0, -1, 0).getType();
        return ground == (crop == Material.NETHER_WART ? Material.SOUL_SAND : Material.FARMLAND);
    }

    private static boolean takeSeed(Player player, Material seed) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }
        return player.getInventory().removeItem(new ItemStack(seed)).isEmpty();
    }
}
