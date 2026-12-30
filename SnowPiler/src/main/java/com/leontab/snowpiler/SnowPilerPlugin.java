package com.leontab.snowpiler;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class SnowPilerPlugin extends JavaPlugin {

    private static final int RADIUS = 40;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
    }

    private void tick() {
        int speed = Math.max(0, Math.min(50, getConfig().getInt("speed", 6)));
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (Player player : getServer().getOnlinePlayers()) {
            World world = player.getWorld();
            if (world.getEnvironment() != World.Environment.NORMAL) {
                continue;
            }
            for (int i = 0; i < speed; i++) {
                int x = player.getLocation().getBlockX() + random.nextInt(-RADIUS, RADIUS + 1);
                int z = player.getLocation().getBlockZ() + random.nextInt(-RADIUS, RADIUS + 1);
                if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                    continue;
                }
                Block top = world.getHighestBlockAt(x, z);
                Block snow = top.getType() == Material.SNOW ? top : top.getRelative(BlockFace.UP);
                if (snow.getType() == Material.SNOW) {
                    change(snow, world.hasStorm(), world.getTime() < 12_000);
                }
            }
        }
    }

    /** Snow only lies where it is cold, so the game itself decides about the first layer. */
    void change(Block block, boolean isSnowing, boolean isDay) {
        Snow snow = (Snow) block.getBlockData();
        int most = Math.max(1, Math.min(snow.getMaximumLayers(), getConfig().getInt("most-layers", 5)));
        int layers = snow.getLayers();
        if (isSnowing && layers < most) {
            layers++;
        } else if (!isSnowing && isDay && layers > 1 && getConfig().getBoolean("melts", true)) {
            layers--;
        } else {
            return;
        }
        snow.setLayers(layers);
        block.setBlockData(snow);
    }
}
