package com.leontab.ladderdrop;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class LadderDropPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !player.isSneaking() || event.getClickedBlock().getType() != Material.LADDER
                || event.getItem() == null || event.getItem().getType() != Material.LADDER) {
            return;
        }
        event.setCancelled(true);
        int placed = extend(player, event.getClickedBlock(), event.getItem());
        if (placed > 0) {
            player.playSound(player.getLocation(), Sound.BLOCK_LADDER_PLACE, 1, 1);
        }
    }

    int extend(Player player, Block ladder, ItemStack item) {
        int available = player.getGameMode() == GameMode.CREATIVE ? 64 : item.getAmount();
        BlockData data = ladder.getBlockData();
        Block block = ladder.getRelative(BlockFace.DOWN);
        while (block.getType() == Material.LADDER && block.getY() > block.getWorld().getMinHeight()) {
            block = block.getRelative(BlockFace.DOWN);
        }
        int placed = 0;
        while (placed < available && block.getY() > block.getWorld().getMinHeight() && block.getType().isAir()) {
            // A ladder needs a wall behind it
            Block wall = data instanceof Directional facing ? block.getRelative(facing.getFacing().getOppositeFace())
                    : block;
            BlockPlaceEvent event = new BlockPlaceEvent(block, block.getState(), ladder, item, player, true,
                    EquipmentSlot.HAND);
            if (wall != block && !wall.getType().isSolid()) {
                break;
            }
            getServer().getPluginManager().callEvent(event);
            if (event.isCancelled() || !event.canBuild()) {
                break;
            }
            block.setBlockData(data.clone());
            placed++;
            block = block.getRelative(BlockFace.DOWN);
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - placed);
        }
        return placed;
    }
}
