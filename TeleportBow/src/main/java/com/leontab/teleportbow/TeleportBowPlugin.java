package com.leontab.teleportbow;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class TeleportBowPlugin extends JavaPlugin implements Listener {

    private SpecialItem bow;
    private Cooldown cooldown;
    private NamespacedKey arrowKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("wait-seconds", 5));
        arrowKey = new NamespacedKey(this, "arrow");
        bow = new SpecialItem(this, "teleportbow", Material.BOW, "Teleport bow", "You land where the arrow lands")
                .craftedFrom(1, "GPG", "PBP", "GPG", Map.of('G', Material.GOLD_INGOT, 'P', Material.ENDER_PEARL, 'B',
                        Material.BOW));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bow.give(sender, args);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player player && bow.is(event.getBow()) && !player.isSneaking()
                && cooldown.use(player)) {
            event.getProjectile().getPersistentDataContainer().set(arrowKey, PersistentDataType.BYTE, (byte) 1);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onLand(ProjectileHitEvent event) {
        Projectile arrow = event.getEntity();
        if (!arrow.getPersistentDataContainer().has(arrowKey, PersistentDataType.BYTE)
                || !(arrow.getShooter() instanceof Player player)) {
            return;
        }
        arrow.getPersistentDataContainer().remove(arrowKey);
        if (!player.isOnline() || player.isDead() || !player.getWorld().equals(arrow.getWorld())) {
            return;
        }
        Location place = arrow.getLocation();
        if (event.getHitBlock() != null && event.getHitBlockFace() != null) {
            // The middle of the block in front, so nobody ends up inside a wall
            place = event.getHitBlock().getRelative(event.getHitBlockFace()).getLocation().add(0.5, 0, 0.5);
        }
        place.setYaw(player.getLocation().getYaw());
        place.setPitch(player.getLocation().getPitch());
        player.setFallDistance(0);
        player.teleport(place, PlayerTeleportEvent.TeleportCause.PLUGIN);
        player.getWorld().playSound(place, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
        arrow.remove();
    }
}
