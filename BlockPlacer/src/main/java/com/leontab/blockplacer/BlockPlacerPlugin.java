package com.leontab.blockplacer;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class BlockPlacerPlugin extends JavaPlugin implements Listener {

    private static final String NAME = "placer";
    private static final Map<Material, Material> SEEDS = Map.of(Material.WHEAT_SEEDS, Material.WHEAT, Material.CARROT,
            Material.CARROTS, Material.POTATO, Material.POTATOES, Material.BEETROOT_SEEDS, Material.BEETROOTS);

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns the block that this item becomes at this place, or null. */
    static Material blockFor(ItemStack item, Block target) {
        Material below = target.getRelative(BlockFace.DOWN).getType();
        if (SEEDS.containsKey(item.getType())) {
            return below == Material.FARMLAND ? SEEDS.get(item.getType()) : null;
        }
        // Everything else needs a special place or has items inside
        boolean isSimple = item.getType().isBlock() && item.getType().isSolid() && item.getType().isOccluding()
                && !item.getType().name().endsWith("SHULKER_BOX");
        return isSimple ? item.getType() : null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent event) {
        Block block = event.getBlock();
        if (!(block.getState() instanceof org.bukkit.block.Dispenser dispenser) || dispenser.getCustomName() == null
                || !dispenser.getCustomName().equalsIgnoreCase(NAME)) {
            return;
        }
        event.setCancelled(true);
        Block target = block.getRelative(((Directional) block.getBlockData()).getFacing());
        // The event takes the item out for a moment, so the inventory is only right afterwards
        getServer().getScheduler().runTask(this, () -> place(block, target));
    }

    private void place(Block block, Block target) {
        if (!(block.getState() instanceof org.bukkit.block.Dispenser dispenser) || !target.getType().isAir()) {
            return;
        }
        for (ItemStack item : dispenser.getInventory().getContents()) {
            Material material = item == null ? null : blockFor(item, target);
            if (material != null) {
                target.setType(material);
                target.getWorld().playSound(target.getLocation(), Sound.BLOCK_STONE_PLACE, 1, 1);
                ItemStack one = item.clone();
                one.setAmount(1);
                dispenser.getInventory().removeItem(one);
                return;
            }
        }
    }
}
