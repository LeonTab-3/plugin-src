package com.leontab.explosivebow;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class ExplosiveBowPlugin extends JavaPlugin implements Listener {

    private SpecialItem bow;
    private Cooldown cooldown;
    private NamespacedKey arrowKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("wait-seconds", 3));
        arrowKey = new NamespacedKey(this, "arrow");
        bow = new SpecialItem(this, "explosivebow", Material.BOW, "Explosive bow", "Its arrows explode")
                .craftedFrom(1, "GTG", "TBT", "GTG", Map.of('G', Material.GUNPOWDER, 'T', Material.TNT, 'B',
                        Material.BOW));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bow.give(sender, args);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player player && bow.is(event.getBow())) {
            if (cooldown.use(player)) {
                event.getProjectile().getPersistentDataContainer().set(arrowKey, PersistentDataType.BYTE, (byte) 1);
            } else {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onLand(ProjectileHitEvent event) {
        Projectile arrow = event.getEntity();
        if (!arrow.getPersistentDataContainer().has(arrowKey, PersistentDataType.BYTE)) {
            return;
        }
        arrow.getPersistentDataContainer().remove(arrowKey);
        float power = (float) Math.max(0, Math.min(10, getConfig().getDouble("power", 2)));
        Entity shooter = arrow.getShooter() instanceof Entity entity ? entity : arrow;
        arrow.getWorld().createExplosion(placeOf(event), power, false,
                getConfig().getBoolean("break-blocks", false), shooter);
        arrow.remove();
    }

    /** The arrow itself is still up to three blocks away when this event comes, because it is so fast. */
    private static Location placeOf(ProjectileHitEvent event) {
        if (event.getHitEntity() != null) {
            return event.getHitEntity().getLocation();
        }
        Block block = event.getHitBlock();
        BlockFace side = event.getHitBlockFace();
        return block == null || side == null ? event.getEntity().getLocation()
                : block.getRelative(side).getLocation().add(0.5, 0.5, 0.5);
    }
}
