package com.leontab.healthbar;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class HealthBarPlugin extends JavaPlugin implements Listener {

    private boolean showPlayers;
    private int length;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        showPlayers = getConfig().getBoolean("players", true);
        length = Math.max(1, Math.min(40, getConfig().getInt("length", 10)));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (!(attacker instanceof Player player) || !player.hasPermission("healthbar.use")
                || !(event.getEntity() instanceof LivingEntity victim) || victim instanceof ArmorStand
                || victim.equals(player) || victim instanceof Player && !showPlayers) {
            return;
        }
        // The damage happens after the event
        getServer().getScheduler().runTask(this, () -> player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                new TextComponent(describe(victim))));
    }

    String describe(LivingEntity entity) {
        AttributeInstance attribute = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        double max = attribute == null ? 20 : attribute.getValue();
        return ChatColor.WHITE + entity.getName() + " " + bar(entity.isDead() ? 0 : entity.getHealth(), max, length);
    }

    static String bar(double health, double max, int length) {
        // Rounded up, so only the dead have no heart left
        int full = (int) Math.min(length, Math.ceil(health / max * length));
        return ChatColor.RED + "❤".repeat(full) + ChatColor.DARK_GRAY + "❤".repeat(length - full)
                + ChatColor.WHITE + " " + (int) Math.ceil(health) + "/" + (int) Math.ceil(max);
    }
}
