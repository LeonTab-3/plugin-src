package com.leontab.chickenhunt;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private final Map<Chicken, Integer> values = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Chicken Hunt", "chickenhunt", 2);
    }

    @Override
    void prepare() {
        values.clear();
    }

    @Override
    void equip(Player player) {
        ItemStack bow = new ItemStack(Material.BOW);
        bow.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
        player.getInventory().setItem(0, bow);
        player.getInventory().setItem(8, new ItemStack(Material.ARROW));
        player.getInventory().setHeldItemSlot(0);
    }

    @Override
    void tick() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int radius = Math.max(4, Math.min(40, plugin.getConfig().getInt("radius", 12)));
        Location place = middle.clone().add(random.nextInt(-radius, radius + 1), random.nextInt(10, 18),
                random.nextInt(-radius, radius + 1));
        if (!place.getBlock().getType().isSolid()) {
            spawn(place, random.nextInt(8) == 0);
        }
        values.keySet().removeIf(chicken -> {
            // Who lands has escaped
            boolean landed = chicken.getLocation().getY() < middle.getY() + 1.5 || !chicken.isValid();
            if (landed) {
                chicken.remove();
            }
            return landed;
        });
    }

    Chicken spawn(Location place, boolean golden) {
        Chicken chicken = keep(place.getWorld().spawn(place, Chicken.class));
        if (golden) {
            chicken.setGlowing(true);
            chicken.setCustomName(ChatColor.GOLD + "Golden chicken");
        }
        values.put(chicken, golden ? 5 : 1);
        return chicken;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Chicken chicken) || !values.containsKey(chicken)) {
            return;
        }
        event.setCancelled(true);
        if (event.getDamager() instanceof Projectile arrow && arrow.getShooter() instanceof Player player
                && points.containsKey(player)) {
            int value = values.remove(chicken);
            chicken.remove();
            arrow.remove();
            points.merge(player, value, Integer::sum);
            player.sendMessage(ChatColor.GREEN + "+" + value + " (" + points.get(player) + ")");
            player.playSound(player.getLocation(), Sound.ENTITY_CHICKEN_HURT, 1, 1);
        }
    }
}
