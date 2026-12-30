package com.leontab.oldcombat;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class OldCombatPlugin extends JavaPlugin implements Listener {

    private static final double NORMAL = 4;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getOnlinePlayers().forEach(this::makeFast);
    }

    @Override
    public void onDisable() {
        getServer().getOnlinePlayers().forEach(OldCombatPlugin::reset);
    }

    void makeFast(Player player) {
        AttributeInstance speed = player.getAttribute(Attribute.GENERIC_ATTACK_SPEED);
        if (speed != null) {
            speed.setBaseValue(Math.max(1, Math.min(1000, getConfig().getDouble("attack-speed", 24))));
        }
    }

    /** The speed is saved with the player, so it goes back before that. */
    private static void reset(Player player) {
        AttributeInstance speed = player.getAttribute(Attribute.GENERIC_ATTACK_SPEED);
        if (speed != null) {
            speed.setBaseValue(NORMAL);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // One tick later, so no other plugin or the saved data changes it back
        getServer().getScheduler().runTask(this, () -> makeFast(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        reset(event.getPlayer());
    }

    /** An axe is this much stronger than the sword. */
    static double tooMuch(Material hand) {
        return switch (hand) {
            case WOODEN_AXE, GOLDEN_AXE -> 3;
            case STONE_AXE -> 4;
            case IRON_AXE -> 3;
            case DIAMOND_AXE, NETHERITE_AXE -> 2;
            default -> 0;
        };
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK
                && !getConfig().getBoolean("sweeping", false)) {
            event.setCancelled(true);
        } else if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && getConfig().getBoolean("weak-axes", true)) {
            double less = tooMuch(player.getInventory().getItemInMainHand().getType());
            event.setDamage(Math.max(Math.min(1, event.getDamage()), event.getDamage() - less));
        }
    }
}
