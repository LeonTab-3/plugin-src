package com.leontab.autocrafter;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class AutoCrafterPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns true if every used slot has one item more than the pattern needs. */
    static boolean isFilled(ItemStack[] items) {
        boolean any = false;
        for (ItemStack item : items) {
            if (item != null && !item.getType().isAir()) {
                any = true;
                if (item.getAmount() < 2) {
                    return false;
                }
            }
        }
        return any;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.DISPENSER || !(block.getState() instanceof Container state)
                || !"Crafter".equalsIgnoreCase(state.getCustomName())) {
            return;
        }
        // It never throws the ingredients
        event.setCancelled(true);
        BlockFace front = ((Directional) block.getBlockData()).getFacing();
        // The item is only back in its slot after the event
        getServer().getScheduler().runTask(this, () -> craft(block, front));
    }

    private void craft(Block block, BlockFace front) {
        if (!(block.getState() instanceof Container container)) {
            return;
        }
        Inventory inventory = container.getInventory();
        ItemStack[] pattern = new ItemStack[9];
        for (int slot = 0; slot < 9; slot++) {
            ItemStack item = inventory.getItem(slot);
            pattern[slot] = item == null ? null : item.clone();
        }
        if (!isFilled(pattern)) {
            return;
        }
        Recipe recipe = Bukkit.getCraftingRecipe(pattern, block.getWorld());
        // Fireworks and dyed armor have no fixed result
        if (recipe == null || recipe.getResult().getType().isAir()) {
            return;
        }
        List<ItemStack> results = new ArrayList<>(List.of(recipe.getResult()));
        for (int slot = 0; slot < 9; slot++) {
            if (pattern[slot] != null) {
                Material rest = pattern[slot].getType().getCraftingRemainingItem();
                if (rest != null) {
                    results.add(new ItemStack(rest));
                }
                pattern[slot].setAmount(pattern[slot].getAmount() - 1);
                inventory.setItem(slot, pattern[slot]);
            }
        }
        for (ItemStack result : results) {
            Block target = block.getRelative(front);
            // Into a chest in front of it, otherwise on the ground
            Collection<ItemStack> left = target.getState() instanceof Container chest
                    ? chest.getInventory().addItem(result).values() : List.of(result);
            left.forEach(item -> block.getWorld().dropItem(target.getLocation().add(0.5, 0.5, 0.5), item)
                    .setVelocity(new Vector()));
        }
    }
}
