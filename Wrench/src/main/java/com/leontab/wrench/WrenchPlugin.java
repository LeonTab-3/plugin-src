package com.leontab.wrench;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.Piston;
import org.bukkit.block.data.type.PistonHead;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Other plugins see the turn as a change by the player, so protected places stay protected. */
public class WrenchPlugin extends JavaPlugin implements Listener {

    private SpecialItem wrench;

    @Override
    public void onEnable() {
        wrench = new SpecialItem(this, "wrench", Material.IRON_NUGGET, "Wrench", "Right-click: turn a block",
                "Sneak: turn it upside down").craftedFrom(1, "IRI", " I ", "   ", Map.of('I', Material.IRON_INGOT, 'R',
                Material.REDSTONE));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return wrench.give(sender, args);
    }

    /** Returns the turned block, or null if it cannot be turned. */
    static BlockData turn(BlockData old, boolean upsideDown) {
        BlockData data = old.clone();
        // Half a door, bed or big chest would break the other half
        if (data instanceof Bed || data instanceof Door || data instanceof PistonHead
                || data instanceof org.bukkit.block.data.type.Chest chest
                && chest.getType() != org.bukkit.block.data.type.Chest.Type.SINGLE
                || data instanceof Piston piston && piston.isExtended()) {
            return null;
        }
        if (upsideDown) {
            if (data instanceof Stairs stairs) {
                stairs.setHalf(stairs.getHalf() == Bisected.Half.TOP ? Bisected.Half.BOTTOM : Bisected.Half.TOP);
                return data;
            }
            if (data instanceof Slab slab && slab.getType() != Slab.Type.DOUBLE) {
                slab.setType(slab.getType() == Slab.Type.TOP ? Slab.Type.BOTTOM : Slab.Type.TOP);
                return data;
            }
            return null;
        }
        if (data instanceof Directional directional) {
            directional.setFacing(next(List.copyOf(new TreeSet<>(directional.getFaces())), directional.getFacing()));
            return data;
        }
        if (data instanceof Orientable orientable) {
            orientable.setAxis(next(List.copyOf(new TreeSet<>(orientable.getAxes())), orientable.getAxis()));
            return data;
        }
        return null;
    }

    static <T> T next(List<T> all, T now) {
        return all.get((all.indexOf(now) + 1) % all.size());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !wrench.is(event.getItem()) || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        event.setCancelled(true);
        BlockData turned = turn(block.getBlockData(), event.getPlayer().isSneaking());
        if (turned == null) {
            event.getPlayer().sendMessage(ChatColor.RED + "This block cannot be turned.");
            return;
        }
        BlockPlaceEvent place = new BlockPlaceEvent(block, block.getState(), block, event.getItem(), event.getPlayer(),
                true, EquipmentSlot.HAND);
        getServer().getPluginManager().callEvent(place);
        if (!place.isCancelled()) {
            block.setBlockData(turned);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_IRON_DOOR_OPEN, 0.5f, 2);
        }
    }
}
