package com.leontab.paintbrush;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class PaintBrushPlugin extends JavaPlugin implements Listener {

    private SpecialItem brush;

    @Override
    public void onEnable() {
        brush = new SpecialItem(this, "paintbrush", Material.BRUSH, "Paint brush", "Hold a dye in your second hand",
                "and right-click a colored block").craftedFrom(1, " W ", " F ", " S ", Map.of('W', Material.WHITE_WOOL,
                'F', Material.FEATHER, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return brush.give(sender, args);
    }

    /** Returns the same kind of block in another color, or null if it has no color. */
    static Material paint(Material block, Material dye) {
        if (!dye.name().endsWith("_DYE")) {
            return null;
        }
        String color = dye.name().substring(0, dye.name().length() - "_DYE".length());
        for (DyeColor old : DyeColor.values()) {
            String start = old.name() + "_";
            // Red sand and blue ice are no dyed blocks: their other colors do not exist
            if (block.name().startsWith(start)) {
                Material painted = Material.getMaterial(color + "_" + block.name().substring(start.length()));
                if (painted != null && painted.isBlock()) {
                    return painted;
                }
            }
        }
        return switch (block) {
            case GLASS -> Material.getMaterial(color + "_STAINED_GLASS");
            case GLASS_PANE -> Material.getMaterial(color + "_STAINED_GLASS_PANE");
            case TERRACOTTA -> Material.getMaterial(color + "_TERRACOTTA");
            default -> null;
        };
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        if (block == null || event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !brush.is(event.getItem()) || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        event.setCancelled(true);
        Material painted = paint(block.getType(), player.getInventory().getItemInOffHand().getType());
        // Beds have two halves, and boxes and banners would lose what is in them
        if (painted == null || block.getState() instanceof TileState) {
            player.sendMessage(ChatColor.RED + "Hold a dye in your second hand and click a colored block.");
            return;
        }
        BlockPlaceEvent place = new BlockPlaceEvent(block, block.getState(), block, event.getItem(), player, true,
                EquipmentSlot.HAND);
        getServer().getPluginManager().callEvent(place);
        if (!place.isCancelled()) {
            // The state holds the direction of a block, the sides of a pane and the number of candles
            String old = block.getBlockData().getAsString();
            int state = old.indexOf('[');
            if (state < 0) {
                block.setType(painted);
            } else {
                block.setBlockData(painted.createBlockData(old.substring(state)));
            }
            block.getWorld().playSound(block.getLocation(), Sound.ITEM_DYE_USE, 1, 1);
        }
    }
}
