package com.leontab.doorcloser;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class DoorCloserPlugin extends JavaPlugin implements Listener {

    private final Map<Block, BukkitTask> closing = new HashMap<>();
    private long ticks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ticks = Math.max(1, getConfig().getLong("seconds", 5)) * 20;
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Both halves of a door count as the lower one. */
    private static Block lower(Block block) {
        return block.getBlockData() instanceof Door door && door.getHalf() == Bisected.Half.TOP
                ? block.getRelative(BlockFace.DOWN) : block;
    }

    private boolean isUsed(Block block) {
        return block.getBlockData() instanceof Openable
                && (getConfig().getBoolean("trapdoors") || !(block.getBlockData() instanceof TrapDoor))
                // Nobody opens iron doors by hand
                && block.getType() != Material.IRON_DOOR && block.getType() != Material.IRON_TRAPDOOR;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getHand() == EquipmentSlot.HAND
                && event.useInteractedBlock() != Event.Result.DENY && isUsed(event.getClickedBlock())) {
            Block block = lower(event.getClickedBlock());
            BukkitTask old = closing.put(block,
                    getServer().getScheduler().runTaskLater(this, () -> close(block), ticks));
            if (old != null) {
                old.cancel();
            }
        }
    }

    private void close(Block block) {
        closing.remove(block);
        if (block.getBlockData() instanceof Openable door && door.isOpen()
                && !(door instanceof Powerable powerable && powerable.isPowered())) {
            door.setOpen(false);
            block.setBlockData(door);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_WOODEN_DOOR_CLOSE, 1, 1);
        }
    }
}
