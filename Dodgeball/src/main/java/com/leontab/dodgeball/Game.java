package com.leontab.dodgeball;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private final Map<UUID, Integer> lives = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Dodgeball", "dodgeball", 2);
    }

    @Override
    void prepare() {
        lives.clear();
        points.keySet().forEach(player -> lives.put(player.getUniqueId(),
                Math.max(1, plugin.getConfig().getInt("lives", 3))));
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, new ItemStack(Material.SNOWBALL, 3));
    }

    @Override
    void tick() {
        for (Player player : points.keySet()) {
            if (!player.getInventory().contains(Material.SNOWBALL, 5)) {
                player.getInventory().addItem(new ItemStack(Material.SNOWBALL));
            }
        }
    }

    @EventHandler
    public void onLand(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Snowball && event.getHitEntity() instanceof Player victim
                && event.getEntity().getShooter() instanceof Player thrower && !thrower.equals(victim)
                && points.containsKey(victim) && points.containsKey(thrower)) {
            hit(thrower, victim);
        }
    }

    private void hit(Player thrower, Player victim) {
        points.merge(thrower, 1, Integer::sum);
        thrower.playSound(thrower.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1, 1);
        int left = lives.merge(victim.getUniqueId(), -1, Integer::sum);
        if (left <= 0) {
            out(victim, thrower.getName() + " hit " + victim.getName() + " out!");
        } else {
            victim.sendMessage(ChatColor.RED + thrower.getName() + " hit you. Lives: " + left);
        }
    }
}
