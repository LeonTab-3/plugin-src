package com.leontab.parry;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ParryPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Long> tries = new HashMap<>();
    private boolean isGoingBack;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static boolean isArmed(Player player) {
        String hand = player.getInventory().getItemInMainHand().getType().name();
        return hand.endsWith("_SWORD") || hand.endsWith("_AXE");
    }

    /** Remembers the try, unless the last one was only a moment ago. */
    void begin(UUID player, long now) {
        long cooldown = (long) (Math.max(0, getConfig().getDouble("cooldown", 3)) * 1000);
        Long last = tries.get(player);
        if (last == null || now - last >= cooldown) {
            tries.put(player, now);
        }
    }

    boolean parries(UUID player, long now) {
        Long last = tries.get(player);
        return last != null && now - last <= Math.max(50, Math.min(2000, getConfig().getLong("milliseconds", 300)));
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (event.isSneaking() && isArmed(event.getPlayer())) {
            begin(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (isGoingBack || !(event.getEntity() instanceof Player player)
                || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof LivingEntity attacker) || !isArmed(player)
                || !parries(player.getUniqueId(), System.currentTimeMillis())) {
            return;
        }
        event.setCancelled(true);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1, 1.5f);
        player.sendMessage(ChatColor.GREEN + "Parried!");
        isGoingBack = true;
        try {
            attacker.damage(Math.max(0, getConfig().getDouble("damage", 2)), player);
        } finally {
            isGoingBack = false;
        }
        Vector way = attacker.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
        if (way.lengthSquared() > 0.01) {
            attacker.setVelocity(way.normalize().multiply(0.8).setY(0.3));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        tries.remove(event.getPlayer().getUniqueId());
    }
}
