package com.leontab.veinminer;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VeinMinerPlugin extends JavaPlugin implements Listener {

    private int maxBlocks;
    private boolean ores;
    private boolean trees;
    // The blocks broken by this plugin send the same event again. That must not start a new vein.
    private boolean busy;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxBlocks = Math.max(1, getConfig().getInt("max-blocks", 64));
        ores = getConfig().getBoolean("ores", true);
        trees = getConfig().getBoolean("trees", true);
        getServer().getPluginManager().registerEvents(this, this);
    }

    // MONITOR, so that nothing happens when another plugin protects the first block
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (busy || !player.isSneaking() || player.getGameMode() != GameMode.SURVIVAL) {
            return;
        }
        Material tool = player.getInventory().getItemInMainHand().getType();
        if (!fits(tool, event.getBlock().getType())) {
            return;
        }

        List<Block> vein = findVein(event.getBlock());
        busy = true;
        try {
            for (Block block : vein) {
                // breakBlock asks other plugins, uses up the tool and drops the items like normal mining
                player.breakBlock(block);
                if (player.getInventory().getItemInMainHand().getType() != tool) {
                    break; // The tool broke
                }
            }
        } finally {
            busy = false;
        }
    }

    private boolean fits(Material tool, Material block) {
        if (tool.name().endsWith("_PICKAXE")) {
            return ores && (block.name().endsWith("_ORE") || block == Material.ANCIENT_DEBRIS);
        }
        return trees && tool.name().endsWith("_AXE") && Tag.LOGS.isTagged(block);
    }

    /** Finds all connected blocks of the same kind, without the first one. */
    private List<Block> findVein(Block first) {
        String kind = kindOf(first.getType());
        List<Block> vein = new ArrayList<>();
        Set<Block> seen = new HashSet<>();
        Deque<Block> open = new ArrayDeque<>();
        seen.add(first);
        open.add(first);

        while (!open.isEmpty()) {
            Block block = open.remove();
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        Block neighbour = block.getRelative(x, y, z);
                        if (!seen.add(neighbour) || !kindOf(neighbour.getType()).equals(kind)) {
                            continue;
                        }
                        vein.add(neighbour);
                        if (vein.size() + 1 >= maxBlocks) {
                            return vein;
                        }
                        open.add(neighbour);
                    }
                }
            }
        }
        return vein;
    }

    // A vein can reach from stone into deepslate
    private static String kindOf(Material material) {
        String name = material.name();
        return name.startsWith("DEEPSLATE_") && name.endsWith("_ORE") ? name.substring("DEEPSLATE_".length()) : name;
    }
}
