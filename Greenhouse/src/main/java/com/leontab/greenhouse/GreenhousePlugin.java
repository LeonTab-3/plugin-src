package com.leontab.greenhouse;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class GreenhousePlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean isUnderGlass(Block plant) {
        Block block = plant;
        for (int i = 0; i < Math.max(1, Math.min(64, getConfig().getInt("height", 10))); i++) {
            block = block.getRelative(BlockFace.UP);
            if (block.getType().name().contains("GLASS")) {
                return true;
            }
            if (block.getType().isSolid()) {
                return false;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGrow(BlockGrowEvent event) {
        Block block = event.getBlock();
        // Melons, sugar cane and the like grow next to the plant
        if (event.getNewState().getType() != block.getType() || !isUnderGlass(block)
                || ThreadLocalRandom.current().nextInt(100) >= getConfig().getInt("chance", 50)) {
            return;
        }
        getServer().getScheduler().runTask(this, () -> {
            if (block.getBlockData() instanceof Ageable plant && plant.getAge() < plant.getMaximumAge()) {
                plant.setAge(plant.getAge() + 1);
                block.setBlockData(plant);
            }
        });
    }
}
