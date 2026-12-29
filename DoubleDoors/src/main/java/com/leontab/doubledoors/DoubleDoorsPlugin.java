package com.leontab.doubledoors;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Door;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public class DoubleDoorsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** The side on which the other half of a double door stands. */
    static BlockFace sideOfPartner(BlockFace facing, Door.Hinge hinge) {
        // The hinges of a double door are on the outside
        boolean clockwise = hinge == Door.Hinge.LEFT;
        return switch (facing) {
            case NORTH -> clockwise ? BlockFace.EAST : BlockFace.WEST;
            case EAST -> clockwise ? BlockFace.SOUTH : BlockFace.NORTH;
            case SOUTH -> clockwise ? BlockFace.WEST : BlockFace.EAST;
            default -> clockwise ? BlockFace.NORTH : BlockFace.SOUTH;
        };
    }

    // Late, because other plugins may keep the door closed. Sneaking players move only one half.
    @EventHandler(priority = EventPriority.MONITOR)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND || block == null
                || event.useInteractedBlock() == Event.Result.DENY || event.getPlayer().isSneaking()
                || !(block.getBlockData() instanceof Door before)) {
            return;
        }
        // The door only moves after the event. Iron doors do not move at all.
        getServer().getScheduler().runTask(this, () -> {
            if (block.getBlockData() instanceof Door door && door.isOpen() != before.isOpen()) {
                movePartner(block, door);
            }
        });
    }

    private static void movePartner(Block block, Door door) {
        Block partner = block.getRelative(sideOfPartner(door.getFacing(), door.getHinge()));
        if (partner.getType() != block.getType() || !(partner.getBlockData() instanceof Door other)
                || other.getFacing() != door.getFacing() || other.getHinge() == door.getHinge()
                || other.getHalf() != door.getHalf() || other.isOpen() == door.isOpen()) {
            return;
        }
        // A door is two blocks high
        Block second = partner.getRelative(other.getHalf() == Bisected.Half.BOTTOM ? BlockFace.UP : BlockFace.DOWN);
        for (Block half : new Block[]{partner, second}) {
            if (half.getType() == block.getType() && half.getBlockData() instanceof Door data) {
                data.setOpen(door.isOpen());
                half.setBlockData(data, false);
            }
        }
    }
}
