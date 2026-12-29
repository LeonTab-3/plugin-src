package com.leontab.torcharrows;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/** The torch comes from the other hand of the player who shoots. */
public class TorchArrowsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "torch");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static boolean isTorch(Material type) {
        return type == Material.TORCH || type == Material.SOUL_TORCH;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getProjectile() instanceof AbstractArrow arrow)
                || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        ItemStack torch = player.getInventory().getItemInOffHand();
        if (!isTorch(torch.getType())) {
            return;
        }
        arrow.getPersistentDataContainer().set(key, PersistentDataType.STRING, torch.getType().name());
        if (player.getGameMode() != GameMode.CREATIVE) {
            torch.setAmount(torch.getAmount() - 1);
            player.getInventory().setItemInOffHand(torch);
        } else {
            arrow.setPickupStatus(AbstractArrow.PickupStatus.CREATIVE_ONLY);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        String name = event.getEntity().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (name == null) {
            return;
        }
        event.getEntity().getPersistentDataContainer().remove(key); // Some arrows hit more than once
        Material torch = Material.valueOf(name);
        Block hit = event.getHitBlock();
        BlockFace side = event.getHitBlockFace();
        if (hit != null && side != null && event.getEntity().getShooter() instanceof Player player
                && place(torch, hit, side, player)) {
            return;
        }
        Location location = hit == null || side == null ? event.getEntity().getLocation()
                : hit.getRelative(side).getLocation().add(0.5, 0.5, 0.5);
        location.getWorld().dropItem(location, new ItemStack(torch));
    }

    /** The kind of torch for this side of a block, or null when none holds there. */
    static Material formOf(Material torch, BlockFace side) {
        return switch (side) {
            case UP -> torch;
            case NORTH, EAST, SOUTH, WEST -> torch == Material.TORCH ? Material.WALL_TORCH : Material.SOUL_WALL_TORCH;
            default -> null;
        };
    }

    private boolean place(Material torch, Block hit, BlockFace side, Player player) {
        Block block = hit.getRelative(side);
        Material form = formOf(torch, side);
        if (form == null || !block.getType().isAir()) {
            return false;
        }
        BlockData data = form.createBlockData();
        if (data instanceof Directional wall) {
            wall.setFacing(side);
        }
        if (!block.canPlace(data)) {
            return false;
        }
        BlockState before = block.getState();
        block.setBlockData(data, false);
        // Other plugins may protect this place
        BlockPlaceEvent event = new BlockPlaceEvent(block, before, hit, new ItemStack(torch), player, true,
                EquipmentSlot.OFF_HAND);
        getServer().getPluginManager().callEvent(event);
        if (event.isCancelled() || !event.canBuild()) {
            before.update(true, false);
            return false;
        }
        return true;
    }
}
