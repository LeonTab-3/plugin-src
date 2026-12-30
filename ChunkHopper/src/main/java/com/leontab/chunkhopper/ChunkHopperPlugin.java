package com.leontab.chunkhopper;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Hopper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ChunkHopperPlugin extends JavaPlugin implements Listener {

    private static final String NAME = "collector";
    private static final int WORK_TICKS = 40;

    private final Set<Block> hoppers = new HashSet<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                find(chunk);
            }
        }
        getServer().getScheduler().runTaskTimer(this, this::work, WORK_TICKS, WORK_TICKS);
    }

    private static boolean isCollector(BlockState state) {
        return state instanceof Hopper hopper && hopper.getCustomName() != null
                && hopper.getCustomName().equalsIgnoreCase(NAME);
    }

    private void find(Chunk chunk) {
        for (BlockState state : chunk.getTileEntities()) {
            if (isCollector(state)) {
                hoppers.add(state.getBlock());
            }
        }
    }

    @EventHandler
    public void onLoad(ChunkLoadEvent event) {
        find(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (isCollector(event.getBlock().getState())) {
            hoppers.add(event.getBlock());
        }
    }

    private void work() {
        hoppers.removeIf(block -> {
            if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
                return true; // It is found again when the chunk loads
            }
            if (!(block.getState() instanceof Hopper hopper) || !isCollector(hopper)) {
                return true;
            }
            for (Entity entity : block.getChunk().getEntities()) {
                // Fresh items could still be in the way to a player who threw them
                if (entity instanceof Item item && item.getPickupDelay() <= 0) {
                    collect(item, hopper.getInventory());
                }
            }
            return false;
        });
    }

    static void collect(Item item, Inventory inventory) {
        Map<Integer, ItemStack> rest = inventory.addItem(item.getItemStack().clone());
        if (rest.isEmpty()) {
            item.remove();
        } else {
            item.setItemStack(rest.values().iterator().next());
        }
    }
}
