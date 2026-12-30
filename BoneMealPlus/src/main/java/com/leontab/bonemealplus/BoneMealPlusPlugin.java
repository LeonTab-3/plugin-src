package com.leontab.bonemealplus;

import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class BoneMealPlusPlugin extends JavaPlugin implements Listener {

    private static final int MAX_HEIGHT = 3;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Lets a plant grow. Returns false if it already is as big as possible. */
    static boolean grow(Block block) {
        Material type = block.getType();
        if (type == Material.SUGAR_CANE || type == Material.CACTUS) {
            Block bottom = block;
            while (bottom.getRelative(BlockFace.DOWN).getType() == type) {
                bottom = bottom.getRelative(BlockFace.DOWN);
            }
            for (int height = 1; height < MAX_HEIGHT; height++) {
                Block next = bottom.getRelative(0, height, 0);
                if (next.getType() == type) {
                    continue;
                }
                if (!next.getType().isAir()) {
                    return false;
                }
                next.setType(type);
                return true;
            }
            return false;
        }
        if (type == Material.NETHER_WART && block.getBlockData() instanceof Ageable wart
                && wart.getAge() < wart.getMaximumAge()) {
            wart.setAge(wart.getAge() + 1);
            block.setBlockData(wart);
            return true;
        }
        if (type == Material.VINE) {
            Block below = block.getRelative(BlockFace.DOWN);
            while (below.getType() == Material.VINE) {
                below = below.getRelative(BlockFace.DOWN);
            }
            if (below.getType().isAir()) {
                below.setBlockData(block.getBlockData());
                return true;
            }
            return false;
        }
        if (Tag.SMALL_FLOWERS.isTagged(type) && type != Material.WITHER_ROSE) {
            // A copy of the flower falls down, like with tall flowers
            block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(type));
            return true;
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || item == null || item.getType() != Material.BONE_MEAL
                || event.useItemInHand() == Event.Result.DENY || event.useInteractedBlock() == Event.Result.DENY
                || !grow(event.getClickedBlock())) {
            return;
        }
        event.setCancelled(true);
        event.getClickedBlock().getWorld().playEffect(event.getClickedBlock().getLocation(), Effect.VILLAGER_PLANT_GROW,
                5);
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }
    }
}
