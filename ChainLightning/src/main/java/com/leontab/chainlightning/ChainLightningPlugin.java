package com.leontab.chainlightning;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ChainLightningPlugin extends JavaPlugin implements Listener {

    private SpecialItem sword;
    private boolean jumping;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sword = new SpecialItem(this, "chainlightning", Material.IRON_SWORD, "Lightning sword", "Its hits jump further")
                .craftedFrom(1, " L ", " L ", " S ", Map.of('L', Material.LIGHTNING_ROD, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return sword.give(sender, args);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!jumping && event.getDamager() instanceof Player player && event.getEntity() instanceof LivingEntity victim
                && sword.is(player.getInventory().getItemInMainHand())
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("chance", 40)) {
            chain(player, victim, event.getDamage());
        }
    }

    /** Every jump does two thirds of the damage before. Returns everybody who was hit. */
    List<LivingEntity> chain(Player player, LivingEntity first, double damage) {
        double range = Math.max(1, Math.min(16, getConfig().getDouble("range", 5)));
        List<LivingEntity> hit = new ArrayList<>(List.of(first));
        LivingEntity last = first;
        double left = damage;
        jumping = true;
        try {
            for (int jump = Math.min(20, getConfig().getInt("jumps", 3)); jump > 0; jump--) {
                LivingEntity next = null;
                for (Entity entity : last.getNearbyEntities(range, range, range)) {
                    if (entity instanceof Enemy && entity instanceof LivingEntity living && !living.isDead()
                            && !hit.contains(living)) {
                        next = living;
                        break;
                    }
                }
                if (next == null) {
                    break;
                }
                left *= 2 / 3.0;
                spark(last.getLocation(), next.getLocation());
                next.damage(left, player);
                hit.add(next);
                last = next;
            }
        } finally {
            jumping = false;
        }
        return hit;
    }

    private static void spark(Location from, Location to) {
        Vector way = to.toVector().subtract(from.toVector());
        for (int step = 0; step <= 10; step++) {
            Location place = from.clone().add(way.clone().multiply(step / 10.0)).add(0, 1, 0);
            from.getWorld().playEffect(place, Effect.SMOKE, BlockFace.SELF);
        }
        from.getWorld().playSound(to, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.4f, 2);
    }
}
