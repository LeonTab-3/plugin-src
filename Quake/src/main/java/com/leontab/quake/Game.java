package com.leontab.quake;

import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private final Map<UUID, Long> shots = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Quake", "quake", 2);
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, Items.named(Material.DIAMOND_HOE, ChatColor.AQUA + "Railgun",
                ChatColor.GRAY + "Right-click to shoot"));
        player.getInventory().setHeldItemSlot(0);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100_000, 1));
    }

    @EventHandler
    public void onShoot(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!points.containsKey(player) || !event.getAction().name().startsWith("RIGHT_CLICK")
                || event.getHand() != EquipmentSlot.HAND || event.getItem() == null
                || event.getItem().getType() != Material.DIAMOND_HOE || !mayShoot(player, System.currentTimeMillis())) {
            return;
        }
        Location eyes = player.getEyeLocation();
        RayTraceResult result = player.getWorld().rayTrace(eyes, eyes.getDirection(), 80, FluidCollisionMode.NEVER,
                true,
                0.3, entity -> entity instanceof Player target && !target.equals(player) && points.containsKey(target));
        double length = result == null ? 80 : result.getHitPosition().distance(eyes.toVector());
        for (double step = 1; step < length; step += 0.7) {
            player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK,
                    eyes.clone().add(eyes.getDirection().multiply(step)), 1, 0, 0, 0, 0);
        }
        player.getWorld().playSound(eyes, Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 1, 1.8f);
        if (result != null && result.getHitEntity() instanceof Player victim) {
            hit(player, victim);
        }
    }

    boolean mayShoot(Player player, long now) {
        long pause = (long) (Math.max(0, plugin.getConfig().getDouble("reload", 1.2)) * 1000);
        if (now - shots.getOrDefault(player.getUniqueId(), 0L) < pause) {
            return false;
        }
        shots.put(player.getUniqueId(), now);
        return true;
    }

    void hit(Player shooter, Player victim) {
        say(ChatColor.RED + shooter.getName() + " shot " + victim.getName() + ".");
        // Nobody really dies, so there is no waiting
        victim.teleport(spawnOf(points.keySet().stream().skip(ThreadLocalRandom.current().nextInt(points.size()))
                .findFirst().orElse(victim)));
        victim.playSound(victim.getLocation(), Sound.ENTITY_PLAYER_DEATH, 1, 1);
        score(shooter, 1, Math.max(1, plugin.getConfig().getInt("kills-to-win", 15)));
    }
}
