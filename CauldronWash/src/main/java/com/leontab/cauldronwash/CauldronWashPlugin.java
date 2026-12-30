package com.leontab.cauldronwash;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class CauldronWashPlugin extends JavaPlugin implements Listener {

    private static final int LANDING_TICKS = 20;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns what comes out of the water, or null if nothing changes. */
    static Material wash(Material material) {
        String name = material.name();
        if (name.endsWith("_CONCRETE_POWDER")) {
            return Material.getMaterial(name.substring(0, name.length() - "_POWDER".length()));
        }
        if (name.startsWith("LEGACY_")) {
            return null;
        }
        if (name.endsWith("_WOOL") && material != Material.WHITE_WOOL) {
            return Material.WHITE_WOOL;
        }
        if (name.endsWith("_CARPET") && material != Material.WHITE_CARPET && material != Material.MOSS_CARPET) {
            return Material.WHITE_CARPET;
        }
        if (name.endsWith("_STAINED_GLASS")) {
            return Material.GLASS;
        }
        return name.endsWith("_STAINED_GLASS_PANE") ? Material.GLASS_PANE : null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        Item item = event.getItemDrop();
        if (wash(item.getItemStack().getType()) != null) {
            getServer().getScheduler().runTaskLater(this, () -> washItem(item), LANDING_TICKS);
        }
    }

    private void washItem(Item item) {
        Block block = item.getLocation().getBlock();
        Material washed = wash(item.getItemStack().getType());
        if (item.isDead() || washed == null || block.getType() != Material.WATER_CAULDRON) {
            return;
        }
        Levelled water = (Levelled) block.getBlockData();
        if (water.getLevel() <= 1) {
            block.setType(Material.CAULDRON);
        } else {
            water.setLevel(water.getLevel() - 1);
            block.setBlockData(water);
        }
        item.setItemStack(new ItemStack(washed, item.getItemStack().getAmount()));
        block.getWorld().playSound(block.getLocation(), Sound.ENTITY_GENERIC_SPLASH, 1, 1);
    }
}
