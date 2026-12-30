package com.leontab.turret;

import org.bukkit.Chunk;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Dispenser;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;

public class TurretPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "turret");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
    }

    static boolean isTurret(Block block) {
        return block.getType() == Material.DISPENSER && block.getState() instanceof Dispenser dispenser
                && "Turret".equalsIgnoreCase(dispenser.getCustomName());
    }

    private void tick() {
        Set<Chunk> chunks = new HashSet<>();
        for (Player player : getServer().getOnlinePlayers()) {
            Chunk middle = player.getLocation().getChunk();
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (player.getWorld().isChunkLoaded(middle.getX() + x, middle.getZ() + z)) {
                        chunks.add(player.getWorld().getChunkAt(middle.getX() + x, middle.getZ() + z));
                    }
                }
            }
        }
        for (Chunk chunk : chunks) {
            for (BlockState state : chunk.getTileEntities()) {
                if (state instanceof Dispenser && isTurret(state.getBlock())) {
                    shoot(state.getBlock(), ((Dispenser) state).getInventory());
                }
            }
        }
    }

    LivingEntity target(Block turret) {
        double range = Math.max(1, Math.min(48, getConfig().getDouble("range", 16)));
        Location place = turret.getLocation().clone().add(0.5, 0.5, 0.5);
        LivingEntity closest = null;
        for (Entity entity : turret.getWorld().getNearbyEntities(place, range, range, range)) {
            if (entity instanceof Enemy && entity instanceof LivingEntity living && !living.isDead()
                    && (closest == null || living.getLocation().distanceSquared(place)
                    < closest.getLocation().distanceSquared(place))) {
                closest = living;
            }
        }
        return closest;
    }

    private void shoot(Block turret, Inventory inventory) {
        LivingEntity target = inventory.contains(Material.ARROW) ? target(turret) : null;
        if (target == null) {
            return;
        }
        Location place = turret.getLocation().clone().add(0.5, 0.5, 0.5);
        Vector way = target.getEyeLocation().toVector().subtract(place.toVector());
        double distance = way.length();
        // It starts outside of the block. Without a free line it saves the arrow
        way.normalize();
        Location start = place.clone().add(way.clone().multiply(1.1));
        RayTraceResult wall = turret.getWorld().rayTraceBlocks(start, way, Math.max(0.1, distance - 1.1),
                FluidCollisionMode.NEVER, true);
        if (wall != null) {
            return;
        }
        inventory.removeItem(new ItemStack(Material.ARROW));
        way.setY(way.getY() + distance * 0.006); // Arrows fall a little on the way
        Arrow arrow = turret.getWorld().spawnArrow(start, way, 2.5f, 1);
        arrow.setDamage(Math.max(0, getConfig().getDouble("damage", 5)) / 2.5);
        arrow.setPickupStatus(AbstractArrow.PickupStatus.ALLOWED);
        arrow.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        turret.getWorld().playSound(place, Sound.BLOCK_DISPENSER_LAUNCH, 1, 1.2f);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player
                && event.getDamager().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }

    /** Redstone must not empty it. */
    @EventHandler(ignoreCancelled = true)
    public void onDispense(BlockDispenseEvent event) {
        if (isTurret(event.getBlock())) {
            event.setCancelled(true);
        }
    }
}
