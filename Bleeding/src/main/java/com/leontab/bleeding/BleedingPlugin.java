package com.leontab.bleeding;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class BleedingPlugin extends JavaPlugin implements Listener {

    private final Map<LivingEntity, Integer> wounds = new HashMap<>(); // Seconds that are left

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player && event.getEntity() instanceof LivingEntity victim
                && !(victim instanceof ArmorStand) && !(victim instanceof Skeleton)
                && player.getInventory().getItemInMainHand().getType().name().endsWith("_AXE")
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("chance", 25)) {
            wound(victim);
        }
    }

    /** The kind of data depends on the version of the server. */
    private static Object data(Material material) {
        return Effect.STEP_SOUND.getData() == Material.class ? material : material.createBlockData();
    }

    void wound(LivingEntity victim) {
        Integer before = wounds.put(victim, Math.max(1, Math.min(60, getConfig().getInt("seconds", 5))));
        if (before == null && victim instanceof Player player) {
            player.sendMessage(ChatColor.DARK_RED + "You are bleeding! Eat something, or sneak and stand still.");
        }
    }

    private void heal(LivingEntity victim) {
        if (wounds.remove(victim) != null && victim instanceof Player player) {
            player.sendMessage(ChatColor.GREEN + "The bleeding stopped.");
        }
    }

    private void tick() {
        double damage = Math.max(0, getConfig().getDouble("damage", 1));
        for (LivingEntity victim : List.copyOf(wounds.keySet())) {
            boolean isResting = victim instanceof Player player && player.isSneaking()
                    && Math.abs(player.getVelocity().getX()) + Math.abs(player.getVelocity().getZ()) < 0.05;
            int left = wounds.get(victim);
            if (victim.isDead() || !victim.isValid()) {
                wounds.remove(victim);
            } else if (left <= 0 || isResting) {
                heal(victim);
            } else {
                wounds.put(victim, left - 1);
                victim.getWorld().playEffect(victim.getLocation().add(0, 1, 0), Effect.STEP_SOUND,
                        data(Material.REDSTONE_BLOCK));
                if (victim.getHealth() > damage + 0.5) {
                    victim.damage(damage);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        heal(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        wounds.remove(event.getPlayer());
    }
}
