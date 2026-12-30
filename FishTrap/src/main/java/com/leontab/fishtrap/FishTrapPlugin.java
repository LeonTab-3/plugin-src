package com.leontab.fishtrap;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class FishTrapPlugin extends JavaPlugin {

    private static final List<Material> BAIT = List.of(Material.WHEAT_SEEDS, Material.ROTTEN_FLESH, Material.BREAD,
            Material.SPIDER_EYE);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, this::tick, 1200, 1200);
    }

    static boolean isTrap(Block block) {
        if (block.getType() != Material.BARREL || !(block.getState() instanceof Barrel barrel)
                || !"Fish trap".equalsIgnoreCase(barrel.getCustomName())) {
            return false;
        }
        return hasWater(block);
    }

    static boolean hasWater(Block block) {
        int water = 0;
        for (BlockFace side : List.of(BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
                BlockFace.WEST)) {
            water += block.getRelative(side).getType() == Material.WATER ? 1 : 0;
        }
        return water >= 3;
    }

    private void tick() {
        Set<Chunk> chunks = new HashSet<>();
        for (Player player : getServer().getOnlinePlayers()) {
            Chunk middle = player.getLocation().getChunk();
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    if (player.getWorld().isChunkLoaded(middle.getX() + x, middle.getZ() + z)) {
                        chunks.add(player.getWorld().getChunkAt(middle.getX() + x, middle.getZ() + z));
                    }
                }
            }
        }
        for (Chunk chunk : chunks) {
            for (BlockState state : chunk.getTileEntities()) {
                if (state instanceof Barrel && isTrap(state.getBlock())
                        && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("percent", 40)) {
                    fish(((Barrel) state).getInventory(), ThreadLocalRandom.current().nextInt(100));
                }
            }
        }
    }

    static Material kind(int number) {
        return number < 55 ? Material.COD : number < 80 ? Material.SALMON : number < 88 ? Material.PUFFERFISH
                : number < 90 ? Material.TROPICAL_FISH : number < 95 ? Material.KELP : Material.INK_SAC;
    }

    /** Uses one bait and puts the catch inside. Returns false without bait or room. */
    static boolean fish(Inventory barrel, int number) {
        for (Material bait : BAIT) {
            if (barrel.contains(bait)) {
                barrel.removeItem(new ItemStack(bait));
                if (barrel.addItem(new ItemStack(kind(number))).isEmpty()) {
                    return true;
                }
                barrel.addItem(new ItemStack(bait));
                return false;
            }
        }
        return false;
    }
}
