package com.leontab.blackhole;

import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Map;

public class BlackHolePlugin extends JavaPlugin {

    private SpecialItem bomb;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bomb = new SpecialItem(this, "blackhole", Material.SNOWBALL, "Black hole bomb", "Keep your distance")
                .craftedFrom(2, " O ", "OEO", " O ", Map.of('O', Material.OBSIDIAN, 'E', Material.ENDER_EYE));
        new Thrown(this, bomb, this::open);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bomb.give(sender, args);
    }

    void open(Location landed, Player player) {
        Location place = landed.clone().add(0, 1, 0);
        int steps = Math.max(1, Math.min(20, getConfig().getInt("seconds", 4))) * 10;
        place.getWorld().playSound(place, Sound.BLOCK_PORTAL_TRIGGER, 1, 0.5f);
        pull(place, player, steps);
    }

    private void pull(Location place, Player player, int stepsLeft) {
        double radius = Math.max(1, Math.min(32, getConfig().getDouble("radius", 9)));
        if (stepsLeft == 0) {
            place.getWorld().playSound(place, Sound.ENTITY_GENERIC_EXPLODE, 1, 0.5f);
            double damage = Math.max(0, getConfig().getDouble("damage", 6));
            for (Entity entity : place.getWorld().getNearbyEntities(place, 2.5, 2.5, 2.5)) {
                if (entity instanceof LivingEntity living && !(entity instanceof ArmorStand)) {
                    living.damage(damage, player);
                }
            }
            return;
        }
        place.getWorld().playEffect(place, Effect.ENDER_SIGNAL, 0);
        for (Entity entity : place.getWorld().getNearbyEntities(place, radius, radius, radius)) {
            boolean isMovable = entity instanceof LivingEntity && !(entity instanceof ArmorStand)
                    || entity instanceof Item;
            if (isMovable && !(entity instanceof Player other && other.getGameMode() == GameMode.SPECTATOR)) {
                entity.setVelocity(force(entity.getLocation().toVector(), place.toVector(), radius));
                entity.setFallDistance(0);
            }
        }
        getServer().getScheduler().runTaskLater(this, () -> pull(place, player, stepsLeft - 1), 2);
    }

    /** Stronger the closer something is, but never faster than the way that is left. */
    static Vector force(Vector from, Vector to, double radius) {
        Vector way = to.clone().subtract(from);
        double distance = way.length();
        if (distance < 0.3) {
            return new Vector();
        }
        double speed = Math.min(distance / 4, 0.15 + 0.5 * Math.max(0, 1 - distance / radius));
        return way.multiply(speed / distance);
    }
}
