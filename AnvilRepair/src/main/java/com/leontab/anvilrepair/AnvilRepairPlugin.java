package com.leontab.anvilrepair;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class AnvilRepairPlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> BETTER = Map.of(Material.DAMAGED_ANVIL, Material.CHIPPED_ANVIL,
            Material.CHIPPED_ANVIL, Material.ANVIL);

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        ItemStack item = event.getItem();
        if (block == null || item == null || event.getAction() != Action.RIGHT_CLICK_BLOCK
                || item.getType() != Material.IRON_BLOCK || !BETTER.containsKey(block.getType())
                || !event.getPlayer().isSneaking() || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        event.setCancelled(true);
        BlockFace facing = ((Directional) block.getBlockData()).getFacing();
        block.setType(BETTER.get(block.getType()));
        Directional data = (Directional) block.getBlockData();
        data.setFacing(facing);
        block.setBlockData(data);
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_ANVIL_USE, 1, 1);
    }
}
