package com.leontab.gravitygun;

import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wither;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GravityGunPlugin extends JavaPlugin implements Listener {

    private static final double HOLD_DISTANCE = 4;

    private final Map<UUID, LivingEntity> held = new HashMap<>();
    private SpecialItem gun;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        gun = new SpecialItem(this, "gravitygun", Material.IRON_HORSE_ARMOR, "Gravity gun",
                "Right-click: pick up a mob", "Left-click: throw it").craftedFrom(1, "III", "EFB", "III", Map.of('I',
                Material.IRON_INGOT, 'E',
                Material.ENDER_EYE, 'F', Material.IRON_BLOCK, 'B', Material.BLAZE_ROD));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::carry, 1, 1);
    }

    @Override
    public void onDisable() {
        held.values().forEach(mob -> mob.setGravity(true));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return gun.give(sender, args);
    }

    private void carry() {
        held.entrySet().removeIf(entry -> {
            Player player = Bukkit.getPlayer(entry.getKey());
            LivingEntity mob = entry.getValue();
            if (player == null || player.isDead() || mob.isDead() || !mob.getWorld().equals(player.getWorld())
                    || !gun.is(player.getInventory().getItemInMainHand())) {
                mob.setGravity(true);
                return true;
            }
            Location goal = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(HOLD_DISTANCE));
            Vector way = goal.toVector().subtract(mob.getLocation().toVector());
            // Slower when it is close, so that it does not swing around
            mob.setVelocity(way.multiply(0.3).multiply(Math.min(1, 1.5 / Math.max(0.01, way.length() * 0.3))));
            mob.setFallDistance(0);
            return false;
        });
    }

    boolean pickUp(Player player, Entity target) {
        if (!(target instanceof LivingEntity mob) || mob instanceof Player || mob instanceof EnderDragon
                || mob instanceof Wither || held.containsValue(mob)) {
            return false;
        }
        mob.leaveVehicle();
        mob.setGravity(false);
        held.put(player.getUniqueId(), mob);
        return true;
    }

    void letGo(Player player, boolean isThrown) {
        LivingEntity mob = held.remove(player.getUniqueId());
        if (mob != null) {
            mob.setGravity(true);
            double power = Math.max(0, Math.min(5, getConfig().getDouble("throw-power", 1.8)));
            mob.setVelocity(isThrown ? player.getEyeLocation().getDirection().multiply(power) : new Vector());
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !gun.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        boolean isLeft = event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK;
        if (isLeft || held.containsKey(player.getUniqueId())) {
            letGo(player, isLeft);
            return;
        }
        double range = Math.max(1, Math.min(50, getConfig().getDouble("range", 15)));
        RayTraceResult hit = player.getWorld().rayTrace(player.getEyeLocation(), player.getEyeLocation().getDirection(),
                range, FluidCollisionMode.NEVER, true, 0.4, entity -> !entity.equals(player));
        if (hit != null && hit.getHitEntity() != null) {
            pickUp(player, hit.getHitEntity());
        }
    }

    /** A click directly on a mob is another event. */
    @EventHandler
    public void onClickMob(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() == EquipmentSlot.HAND && gun.is(player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
            if (held.containsKey(player.getUniqueId())) {
                letGo(player, false);
            } else {
                pickUp(player, event.getRightClicked());
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        letGo(event.getPlayer(), false);
    }
}
