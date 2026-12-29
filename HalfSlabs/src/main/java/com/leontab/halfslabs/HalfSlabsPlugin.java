package com.leontab.halfslabs;

import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Slab;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

public class HalfSlabsPlugin extends JavaPlugin implements Listener {

    private static final int REACH = 7;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Whether somebody who hits a block on this side and at this height (0 to 1) means its upper half. */
    static boolean isUpperHalf(BlockFace side, double height) {
        return side == BlockFace.UP || side != BlockFace.DOWN && height > 0.5;
    }

    // Late, because other plugins may protect the block. Sneaking players break both halves.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Player player = event.getPlayer();
        if (player.isSneaking() || !(block.getBlockData() instanceof Slab slab) || slab.getType() != Slab.Type.DOUBLE) {
            return;
        }
        RayTraceResult hit = player.rayTraceBlocks(REACH);
        if (hit == null || !block.equals(hit.getHitBlock())) {
            return;
        }
        event.setCancelled(true);
        ItemStack tool = player.getInventory().getItemInMainHand();
        boolean drops = event.isDropItems() && player.getGameMode() != GameMode.CREATIVE
                && !block.getDrops(tool, player).isEmpty();
        boolean upper = isUpperHalf(hit.getHitBlockFace(), hit.getHitPosition().getY() - block.getY());
        slab.setType(upper ? Slab.Type.BOTTOM : Slab.Type.TOP);
        block.setBlockData(slab);
        if (drops) {
            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, upper ? 0.75 : 0.25, 0.5),
                    new ItemStack(block.getType()));
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            player.damageItemStack(EquipmentSlot.HAND, 1);
        }
    }
}
