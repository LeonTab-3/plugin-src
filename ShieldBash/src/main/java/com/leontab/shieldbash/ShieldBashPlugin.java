package com.leontab.shieldbash;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class ShieldBashPlugin extends JavaPlugin implements Listener {

    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("cooldown", 4));
        getServer().getPluginManager().registerEvents(this, this);
    }

    static Vector push(Location from, Location to, double power) {
        Vector way = to.toVector().subtract(from.toVector()).setY(0);
        if (way.lengthSquared() < 0.0001) {
            way = from.getDirection().setY(0);
        }
        return (way.lengthSquared() == 0 ? new Vector(0, 0, 1) : way.normalize()).multiply(power).setY(0.4);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity victim)
                || player.getInventory().getItemInMainHand().getType() != Material.SHIELD
                || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK || !cooldown.use(player)) {
            return;
        }
        event.setDamage(Math.max(0, getConfig().getDouble("damage", 2)));
        Vector push = push(player.getLocation(), victim.getLocation(),
                Math.max(0, Math.min(4, getConfig().getDouble("power", 1.2))));
        // The normal knockback comes after the event
        getServer().getScheduler().runTask(this, () -> victim.setVelocity(push));
        ItemStack shield = player.getInventory().getItemInMainHand();
        Damageable meta = (Damageable) shield.getItemMeta();
        meta.setDamage(meta.getDamage() + 5);
        shield.setItemMeta(meta);
        player.getInventory().setItemInMainHand(meta.getDamage() >= shield.getType().getMaxDurability()
                ? new ItemStack(Material.AIR) : shield);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1, 0.8f);
    }
}
