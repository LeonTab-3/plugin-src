package com.leontab.weaponmastery;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class WeaponMasteryPlugin extends JavaPlugin implements Listener {

    private static final List<String> KINDS = List.of("sword", "axe", "bow", "crossbow", "trident");

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    int level(double damage) {
        double one = Math.max(1, getConfig().getDouble("damage-for-level-one", 200));
        return (int) Math.min(Math.max(0, getConfig().getInt("max-level", 10)), Math.sqrt(damage / one));
    }

    private double done(Player player, String kind) {
        return player.getPersistentDataContainer().getOrDefault(new NamespacedKey(this, kind),
                PersistentDataType.DOUBLE,
                0.0);
    }

    static String kind(Entity damager, Player player) {
        if (damager instanceof Trident) {
            return "trident";
        }
        String name = player.getInventory().getItemInMainHand().getType().name().toLowerCase(Locale.ROOT);
        if (damager instanceof AbstractArrow) {
            return name.equals("crossbow") ? "crossbow" : "bow";
        }
        String last = name.substring(name.lastIndexOf('_') + 1);
        return damager.equals(player) && KINDS.contains(last) && !last.equals("bow") && !last.equals("crossbow")
                ? last : null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players use weapons.");
            return true;
        }
        for (String kind : KINDS) {
            double done = done(player, kind);
            int level = level(done);
            double next = Math.max(1, getConfig().getDouble("damage-for-level-one", 200)) * (level + 1) * (level + 1);
            player.sendMessage(ChatColor.GOLD + kind + ChatColor.WHITE + " level " + level + ChatColor.GRAY
                    + (level >= getConfig().getInt("max-level", 10) ? " (highest)"
                    : " (" + (int) done + " of " + (int) next + ")"));
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object source = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (!(source instanceof Player player) || !(event.getEntity() instanceof LivingEntity victim)
                || victim instanceof ArmorStand || victim.equals(player)) {
            return;
        }
        String kind = kind(event.getDamager(), player);
        if (kind == null) {
            return;
        }
        double before = done(player, kind);
        int level = level(before);
        event.setDamage(event.getDamage() * (1 + level * Math.max(0, getConfig().getDouble("percent-per-level",
                2)) / 100));
        // More than the victim had does not count
        double now = before + Math.min(event.getDamage(), victim.getHealth());
        player.getPersistentDataContainer().set(new NamespacedKey(this, kind), PersistentDataType.DOUBLE, now);
        if (level(now) > level) {
            player.sendMessage(ChatColor.GOLD + "Your " + kind + " level is " + level(now) + " now!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1.4f);
        }
    }
}
