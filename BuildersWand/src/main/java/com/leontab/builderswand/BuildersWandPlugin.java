package com.leontab.builderswand;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BuildersWandPlugin extends JavaPlugin implements Listener {

    private SpecialItem wand;
    private int maxBlocks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxBlocks = Math.max(1, Math.min(64, getConfig().getInt("max-blocks", 9)));
        wand = new SpecialItem(this, "builderswand", Material.STICK, "Builder's wand",
                "Right-click the side of a block").craftedFrom(1, "  D", " S ", "S  ", Map.of('D', Material.DIAMOND,
                'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return wand.give(sender, args);
    }

    /** Finds the connected blocks of the same kind on this side, the closest first. */
    static List<Block> findPlaces(Block start, BlockFace side, int max) {
        List<Block> places = new ArrayList<>();
        Deque<Block> queue = new ArrayDeque<>(List.of(start));
        Set<Block> seen = new HashSet<>(queue);
        while (!queue.isEmpty() && places.size() < max) {
            Block block = queue.removeFirst();
            Block front = block.getRelative(side);
            if (block.getType() != start.getType() || !front.getType().isAir()) {
                continue;
            }
            places.add(front);
            for (BlockFace way : new BlockFace[]{BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST,
                    BlockFace.UP, BlockFace.DOWN}) {
                // Only along the wall, not towards the player or into it
                if (way != side && way != side.getOppositeFace() && seen.add(block.getRelative(way))) {
                    queue.addLast(block.getRelative(way));
                }
            }
        }
        return places;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        Block clicked = event.getClickedBlock();
        Player player = event.getPlayer();
        if (clicked == null || event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !wand.is(event.getItem()) || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        event.setCancelled(true);
        Material type = clicked.getType();
        // Blocks with items in them, doors, beds and plants need more than a copy
        if (!type.isSolid() || !type.isOccluding() || !type.isItem() || clicked.getState() instanceof TileState) {
            player.sendMessage(ChatColor.RED + "The wand only works with full blocks.");
            return;
        }
        boolean isFree = player.getGameMode() == GameMode.CREATIVE;
        BlockData look = clicked.getBlockData();
        for (Block place : findPlaces(clicked, event.getBlockFace(), maxBlocks)) {
            ItemStack cost = new ItemStack(type);
            if (!isFree && !player.getInventory().containsAtLeast(cost, 1)) {
                player.sendMessage(ChatColor.RED + "You have no more of these blocks.");
                return;
            }
            if (!place.getWorld().getNearbyEntities(place.getLocation().add(0.5, 0.5, 0.5), 0.5, 0.5, 0.5,
                    LivingEntity.class::isInstance).isEmpty()) {
                continue;
            }
            BlockState before = place.getState();
            place.setBlockData(look);
            BlockPlaceEvent check = new BlockPlaceEvent(place, before, clicked, cost, player, true, EquipmentSlot.HAND);
            getServer().getPluginManager().callEvent(check);
            if (check.isCancelled() || !check.canBuild()) {
                before.update(true, false);
            } else if (!isFree) {
                player.getInventory().removeItem(cost);
            }
        }
        clicked.getWorld().playSound(clicked.getLocation(), Sound.BLOCK_STONE_PLACE, 1, 1);
    }
}
