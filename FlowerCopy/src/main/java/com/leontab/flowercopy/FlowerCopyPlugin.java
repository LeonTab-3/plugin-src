package com.leontab.flowercopy;

import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class FlowerCopyPlugin extends JavaPlugin implements Listener {

    private static final Set<Material> FLOWERS = Set.of(Material.DANDELION, Material.POPPY, Material.BLUE_ORCHID,
            Material.ALLIUM, Material.AZURE_BLUET, Material.RED_TULIP, Material.ORANGE_TULIP, Material.WHITE_TULIP,
            Material.PINK_TULIP, Material.OXEYE_DAISY, Material.CORNFLOWER, Material.LILY_OF_THE_VALLEY);
    private static final Set<Material> GROUND = Set.of(Material.GRASS_BLOCK, Material.DIRT, Material.PODZOL,
            Material.COARSE_DIRT, Material.MOSS_BLOCK);

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        Block flower = event.getClickedBlock();
        ItemStack item = event.getItem();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || item == null || item.getType() != Material.BONE_MEAL
                || !FLOWERS.contains(flower.getType())) {
            return;
        }
        List<Block> free = new ArrayList<>();
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {
                    Block block = flower.getRelative(x, y, z);
                    if (block.getType().isAir() && GROUND.contains(block.getRelative(BlockFace.DOWN).getType())) {
                        free.add(block);
                    }
                }
            }
        }
        if (free.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        Collections.shuffle(free);
        int amount = ThreadLocalRandom.current().nextInt(1, 4);
        free.stream().limit(amount).forEach(block -> block.setType(flower.getType()));
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            ItemStack rest = item.clone();
            rest.setAmount(item.getAmount() - 1);
            event.getPlayer().getInventory().setItem(event.getHand(), rest.getAmount() > 0 ? rest : null);
        }
        flower.getWorld().playEffect(flower.getLocation(), Effect.VILLAGER_PLANT_GROW, 5);
    }
}
