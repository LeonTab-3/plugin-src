package com.leontab.claims;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Ravager;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Wither;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPlaceEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

class ProtectionListener implements Listener {

    // These do not change blocks, so they may be used while looking at a block of somebody else
    private static final Set<Material> HARMLESS_ITEMS = EnumSet.of(Material.BOW, Material.CROSSBOW, Material.SHIELD,
            Material.TRIDENT, Material.ENDER_PEARL, Material.POTION, Material.SPLASH_POTION,
            Material.LINGERING_POTION, Material.FISHING_ROD);

    private final ClaimStore claims;

    ProtectionListener(ClaimStore claims) {
        this.claims = claims;
    }

    private boolean isForbidden(Player player, Location location) {
        UUID owner = claims.ownerAt(location);
        return owner != null && !claims.isTrusted(owner, player.getUniqueId())
                && !player.hasPermission("claims.admin");
    }

    private void check(Cancellable event, Player player, Location location) {
        if (isForbidden(player, location)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "This land is protected.");
        }
    }

    // What players do

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        check(event, event.getPlayer(), event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        check(event, event.getPlayer(), event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        check(event, event.getPlayer(), event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        check(event, event.getPlayer(), event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.getAction() == Action.LEFT_CLICK_BLOCK
                || !isForbidden(event.getPlayer(), block.getLocation())) {
            return;
        }
        // Chests, doors and buttons, but also pressure plates and trampled fields
        event.setUseInteractedBlock(Event.Result.DENY);
        if (event.getItem() != null && !event.getMaterial().isEdible()
                && !HARMLESS_ITEMS.contains(event.getMaterial())) {
            event.setUseItemInHand(Event.Result.DENY);
        }
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && block.getType().isInteractable()) {
            event.getPlayer().sendMessage(ChatColor.RED + "This land is protected.");
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) {
            check(event, event.getPlayer(), event.getRightClicked().getLocation());
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        check(event, event.getPlayer(), event.getRightClicked().getLocation());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlaceEntity(EntityPlaceEvent event) {
        if (event.getPlayer() != null) {
            check(event, event.getPlayer(), event.getEntity().getLocation());
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlaceHanging(HangingPlaceEvent event) {
        if (event.getPlayer() != null) {
            check(event, event.getPlayer(), event.getEntity().getLocation());
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreakHanging(HangingBreakByEntityEvent event) {
        Player player = playerBehind(event.getRemover());
        if (player != null) {
            check(event, player, event.getEntity().getLocation());
        }
    }

    // Animals, villagers and armor stands are protected. Fighting monsters and players stays possible.
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player || event.getEntity() instanceof Enemy) {
            return;
        }
        Player player = playerBehind(event.getDamager());
        if (player != null) {
            check(event, player, event.getEntity().getLocation());
        }
    }

    // Boats and minecarts, some of them with a chest, do not call the event above
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamageVehicle(VehicleDamageEvent event) {
        Player player = event.getAttacker() == null ? null : playerBehind(event.getAttacker());
        if (player != null) {
            check(event, player, event.getVehicle().getLocation());
        }
    }

    /** Returns the player who attacked, shot or lit the TNT, or null. */
    private static Player playerBehind(Entity attacker) {
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        if (attacker instanceof TNTPrimed tnt && tnt.getSource() instanceof Player lighter) {
            return lighter;
        }
        return attacker instanceof Player player ? player : null;
    }

    // What happens by itself

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> claims.ownerAt(block) != null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> claims.ownerAt(block) != null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBurn(BlockBurnEvent event) {
        if (claims.ownerAt(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent event) {
        if (event.getPlayer() != null) {
            check(event, event.getPlayer(), event.getBlock().getLocation());
        } else if (claims.ownerAt(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobChangesBlock(EntityChangeBlockEvent event) {
        Entity entity = event.getEntity();
        if ((entity instanceof Enderman || entity instanceof Wither || entity instanceof Ravager)
                && claims.ownerAt(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    // Water and lava may flow inside the land of one owner, but not into it from outside
    @EventHandler(ignoreCancelled = true)
    public void onFlow(BlockFromToEvent event) {
        if (entersOtherLand(event.getBlock(), event.getToBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        BlockFace direction = event.getDirection();
        // The head of the piston moves too, even when it pushes nothing
        if (entersOtherLand(event.getBlock(), event.getBlock().getRelative(direction))
                || movesOtherLand(event.getBlock(), event.getBlocks(), direction)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (movesOtherLand(event.getBlock(), event.getBlocks(), event.getDirection())) {
            event.setCancelled(true);
        }
    }

    private boolean movesOtherLand(Block piston, List<Block> blocks, BlockFace direction) {
        return blocks.stream().anyMatch(block -> entersOtherLand(piston, block)
                || entersOtherLand(piston, block.getRelative(direction)));
    }

    private boolean entersOtherLand(Block from, Block to) {
        UUID owner = claims.ownerAt(to);
        return owner != null && !Objects.equals(owner, claims.ownerAt(from));
    }
}
