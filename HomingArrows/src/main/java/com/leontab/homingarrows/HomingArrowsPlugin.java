package com.leontab.homingarrows;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Map;

public class HomingArrowsPlugin extends JavaPlugin implements Listener {

    private SpecialItem bow;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bow = new SpecialItem(this, "homingbow", Material.BOW, "Homing bow", "The arrows find their way").craftedFrom(1,
                " E ", " B ", " C ", Map.of('E', Material.ENDER_EYE, 'B', Material.BOW, 'C', Material.COMPASS));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bow.give(sender, args);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player && bow.is(event.getBow())) {
            follow(event.getProjectile(), 120);
        }
    }

    private void follow(Entity arrow, int stepsLeft) {
        getServer().getScheduler().runTaskLater(this, () -> {
            boolean isFlying = arrow.isValid() && arrow.getVelocity().lengthSquared() > 0.01
                    && !(arrow instanceof AbstractArrow shot && shot.isInBlock());
            if (!isFlying) {
                return;
            }
            LivingEntity target = target(arrow);
            if (target != null) {
                Vector way = target.getLocation().clone().add(0, 1,
                        0).toVector().subtract(arrow.getLocation().toVector());
                double turn = Math.max(0, Math.min(1, getConfig().getDouble("turn", 0.3)));
                // A fast arrow would fly past the target in the last moment
                boolean isClose = way.length() < arrow.getVelocity().length() * 2;
                arrow.setVelocity(turned(arrow.getVelocity(), way, turn > 0 && isClose ? 1 : turn));
            }
            if (stepsLeft > 0) {
                follow(arrow, stepsLeft - 1);
            }
        }, 1);
    }

    LivingEntity target(Entity arrow) {
        double range = Math.max(1, Math.min(40, getConfig().getDouble("range", 10)));
        Vector now = arrow.getVelocity().normalize();
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : arrow.getNearbyEntities(range, range, range)) {
            if (entity instanceof Enemy && entity instanceof LivingEntity living && !living.isDead()) {
                Vector way = living.getLocation().add(0, 1, 0).toVector().subtract(arrow.getLocation().toVector());
                double distance = way.length();
                // Only what is in front of the arrow
                if (distance > 0 && distance < bestDistance && way.normalize().dot(now) > 0.3) {
                    best = living;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    /** Same speed, but a bit more in the direction of the target. */
    static Vector turned(Vector now, Vector way, double turn) {
        double speed = now.length();
        return now.clone().normalize().multiply(1 - turn).add(way.clone().normalize().multiply(turn)).normalize()
                .multiply(speed);
    }
}
