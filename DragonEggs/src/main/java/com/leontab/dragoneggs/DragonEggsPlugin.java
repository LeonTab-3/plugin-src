package com.leontab.dragoneggs;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ComplexEntityPart;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class DragonEggsPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Map<UUID, Double>> fighters = new HashMap<>(); // For every dragon

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Entity victim = event.getEntity() instanceof ComplexEntityPart part ? part.getParent() : event.getEntity();
        Object source = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (victim instanceof EnderDragon && source instanceof Player player) {
            fighters.computeIfAbsent(victim.getUniqueId(), id -> new LinkedHashMap<>())
                    .merge(player.getUniqueId(), event.getDamage(), Double::sum);
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof EnderDragon)) {
            return;
        }
        Map<UUID, Double> hits = fighters.remove(event.getEntity().getUniqueId());
        if (hits != null) {
            share(hits);
        }
        if (ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("egg-chance", 100)) {
            // The game puts the first egg there itself, and the dragon needs ten seconds to disappear
            World world = event.getEntity().getWorld();
            getServer().getScheduler().runTaskLater(this, () -> putEgg(world), 300);
        }
    }

    void share(Map<UUID, Double> hits) {
        double all = hits.values().stream().mapToDouble(damage -> damage).sum();
        List<String> names = new ArrayList<>();
        hits.entrySet().stream().sorted(Map.Entry.<UUID, Double>comparingByValue().reversed()).forEach(hit -> {
            Player player = getServer().getPlayer(hit.getKey());
            if (player != null) {
                names.add(player.getName() + " " + Math.round(hit.getValue() / all * 100) + "%");
                Diamonds.give(player, Math.max(0, Math.min(640, getConfig().getInt("diamonds", 5))));
                player.giveExpLevels(Math.max(0, getConfig().getInt("levels", 10)));
            }
        });
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "The dragon is dead! " + String.join(", ", names));
    }

    void putEgg(World world) {
        // On top of the fountain in the middle
        Block place = world.getHighestBlockAt(0, 0);
        if (place.getType() != Material.DRAGON_EGG && place.getY() + 1 < world.getMaxHeight()
                && !place.getType().isAir()) {
            place.getRelative(BlockFace.UP).setType(Material.DRAGON_EGG);
        }
    }
}
