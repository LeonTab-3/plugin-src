package com.leontab.voidsaver;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class VoidSaverPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.VOID || !(event.getEntity() instanceof Player player)
                || !player.hasPermission("voidsaver.use")
                || !getConfig().getStringList("worlds").contains(player.getWorld().getName())
                // /kill is the same kind of damage on some servers
                || player.getLocation().getY() > player.getWorld().getMinHeight()) {
            return;
        }
        event.setCancelled(true);
        player.setFallDistance(0);
        player.teleport(player.getWorld().getSpawnLocation().add(0.5, 0, 0.5));
        player.sendMessage(ChatColor.YELLOW + "You fell into the void, but somebody caught you.");
        double damage = Math.max(0, getConfig().getDouble("damage-hearts")) * 2;
        if (damage > 0) {
            player.setHealth(Math.max(1, player.getHealth() - damage));
        }
    }
}
