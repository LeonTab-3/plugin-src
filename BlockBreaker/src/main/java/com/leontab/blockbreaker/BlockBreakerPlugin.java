package com.leontab.blockbreaker;

import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.data.Directional;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class BlockBreakerPlugin extends JavaPlugin implements Listener {

    private static final String NAME = "breaker";

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean isTool(Material material) {
        String name = material.name();
        return name.endsWith("_PICKAXE") || name.endsWith("_AXE") || name.endsWith("_SHOVEL") || name.endsWith("_HOE")
                || material == Material.SHEARS;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent event) {
        Block block = event.getBlock();
        if (!(block.getState() instanceof org.bukkit.block.Dispenser dispenser) || dispenser.getCustomName() == null
                || !dispenser.getCustomName().equalsIgnoreCase(NAME)) {
            return;
        }
        event.setCancelled(true);
        BlockFace side = ((Directional) block.getBlockData()).getFacing();
        // The event takes the item out for a moment, so the inventory is only right afterwards
        getServer().getScheduler().runTask(this, () -> breakBlock(block, block.getRelative(side)));
    }

    /** The kind of data depends on the version of the server. */
    private static Object data(Material material) {
        return Effect.STEP_SOUND.getData() == Material.class ? material : material.createBlockData();
    }

    private void breakBlock(Block block, Block target) {
        if (!(block.getState() instanceof org.bukkit.block.Dispenser dispenser) || target.getType().isAir()
                || target.isLiquid() || target.getType().getHardness() < 0 || target.getState() instanceof Container) {
            return;
        }
        Inventory inventory = dispenser.getInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack tool = inventory.getItem(slot);
            if (tool != null && isTool(tool.getType()) && target.isPreferredTool(tool)) {
                target.getWorld().playEffect(target.getLocation(), Effect.STEP_SOUND, data(target.getType()));
                target.breakNaturally(tool);
                inventory.setItem(slot, use(tool));
                return;
            }
        }
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_DISPENSER_FAIL, 1, 1);
    }

    /** Returns the tool after one use, or null if it broke. */
    static ItemStack use(ItemStack tool) {
        ItemStack used = tool.clone();
        ItemMeta meta = used.getItemMeta();
        int unbreaking = used.getEnchantmentLevel(Enchantment.DURABILITY);
        if (meta.isUnbreakable() || ThreadLocalRandom.current().nextInt(unbreaking + 1) > 0) {
            return used;
        }
        Damageable damageable = (Damageable) meta;
        damageable.setDamage(damageable.getDamage() + 1);
        used.setItemMeta(meta);
        return damageable.getDamage() >= used.getType().getMaxDurability() ? null : used;
    }
}
