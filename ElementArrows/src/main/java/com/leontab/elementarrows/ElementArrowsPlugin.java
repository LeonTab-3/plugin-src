package com.leontab.elementarrows;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ElementArrowsPlugin extends JavaPlugin implements Listener {

    private final Map<String, SpecialItem> arrows = new LinkedHashMap<>();
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "element");
        add("ice", Material.ICE, "Ice arrow", "Slows down");
        add("storm", Material.FIRE_CHARGE, "Storm arrow", "Burns everything around");
        add("healing", Material.GLISTERING_MELON_SLICE, "Healing arrow", "Heals who you hit");
        add("rope", Material.LEAD, "Rope arrow", "Pulls the victim to you");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void add(String id, Material middle, String name, String lore) {
        arrows.put(id, new SpecialItem(this, id, Material.ARROW, name, lore).craftedFrom(8, "AAA", "AMA", "AAA",
                Map.of('A', Material.ARROW, 'M', middle)));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        SpecialItem arrow = args.length == 1 ? arrows.get(args[0].toLowerCase(Locale.ROOT)) : null;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can get arrows.");
            return true;
        }
        if (arrow == null) {
            return false;
        }
        player.getInventory().addItem(arrow.create(16));
        player.sendMessage(ChatColor.GREEN + "Here are 16 arrows.");
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        arrows.forEach((id, arrow) -> {
            if (arrow.is(event.getConsumable())) {
                event.getProjectile().getPersistentDataContainer().set(key, PersistentDataType.STRING, id);
                // Picking it up again would give a normal arrow, or many with Infinity
                event.setConsumeItem(true);
                if (event.getProjectile() instanceof AbstractArrow flying) {
                    flying.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
                }
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        String id = event.getDamager().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (id == null || !(event.getEntity() instanceof LivingEntity victim)) {
            return;
        }
        switch (id) {
            case "ice" -> victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 100, 2));
            case "storm" -> {
                victim.setFireTicks(100);
                for (Entity entity : victim.getNearbyEntities(3, 2, 3)) {
                    if (entity instanceof LivingEntity) {
                        entity.setFireTicks(60);
                    }
                }
            }
            case "healing" -> {
                event.setCancelled(true);
                victim.setHealth(Math.min(victim.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue(),
                        victim.getHealth() + 6));
                event.getDamager().remove();
            }
            default -> {
                if (event.getDamager() instanceof Projectile arrow && arrow.getShooter() instanceof Entity shooter) {
                    Vector way = shooter.getLocation().toVector().subtract(victim.getLocation().toVector());
                    Vector pull = way.multiply(Math.min(0.25, 3 / Math.max(1, way.length()))).setY(0.4);
                    getServer().getScheduler().runTask(this, () -> victim.setVelocity(pull));
                }
            }
        }
    }
}
