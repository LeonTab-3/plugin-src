package com.leontab.caveins;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class CaveInsPlugin extends JavaPlugin implements Listener {

    private static final Set<Material> LOOSE = Set.of(Material.STONE, Material.DEEPSLATE, Material.TUFF,
            Material.GRANITE, Material.DIORITE, Material.ANDESITE);
    private static final int SUPPORT = 4;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean isSupported(Block block) {
        for (int x = -SUPPORT; x <= SUPPORT; x++) {
            for (int y = -2; y <= 3; y++) {
                for (int z = -SUPPORT; z <= SUPPORT; z++) {
                    if (block.getY() + y < block.getWorld().getMinHeight()) {
                        continue;
                    }
                    String name = block.getRelative(x, y, z).getType().name();
                    if (name.endsWith("_LOG") || name.endsWith("_FENCE") || name.endsWith("_PLANKS")
                            || name.endsWith("_STEM")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** The loose blocks right above the place that would fall into the open. */
    static List<Block> ceiling(Block place) {
        List<Block> found = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 1; y <= 4; y++) {
                    Block block = place.getRelative(x, y, z);
                    if (LOOSE.contains(block.getType())) {
                        if (block.getRelative(BlockFace.DOWN).getType().isAir()) {
                            found.add(block);
                        }
                        break;
                    }
                }
            }
        }
        return found;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMine(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE || !LOOSE.contains(block.getType())
                || block.getY() >= getConfig().getInt("below", 40)
                || ThreadLocalRandom.current().nextDouble(100) >= getConfig().getDouble("chance", 1.5)
                || isSupported(block)) {
            return;
        }
        event.getPlayer().sendMessage(ChatColor.RED + "Crack! The ceiling is coming down.");
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_BREAK, 2, 0.5f);
        getServer().getScheduler().runTaskLater(this, () -> {
            for (Block loose : ceiling(block)) {
                BlockData data = loose.getBlockData();
                loose.setType(Material.AIR);
                FallingBlock falling = loose.getWorld().spawnFallingBlock(loose.getLocation().add(0.5, 0, 0.5), data);
                falling.setHurtEntities(true);
            }
        }, 40);
    }
}
