package com.leontab.fishingnet;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FishingNetPlugin extends JavaPlugin implements Listener {

    private SpecialItem net;
    private final Map<UUID, Integer> cuts = new HashMap<>(); // Cuts that are still needed

    @Override
    public void onEnable() {
        saveDefaultConfig();
        net = new SpecialItem(this, "fishingnet", Material.SNOWBALL, "Net", "Catches everything").craftedFrom(2,
                "NSN", "SSS", "NSN", Map.of('S', Material.STRING, 'N', Material.IRON_NUGGET));
        new Thrown(this, net, this::land);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return net.give(sender, args);
    }

    void land(Location place, Player thrower) {
        double radius = Math.max(0.5, Math.min(10, getConfig().getDouble("radius", 2.5)));
        int ticks = Math.max(1, Math.min(60, getConfig().getInt("seconds", 5))) * 20;
        place.getWorld().playSound(place, Sound.BLOCK_WOOL_FALL, 2, 0.6f);
        for (Entity entity : place.getWorld().getNearbyEntities(place, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity living) || entity.equals(thrower) || entity instanceof ArmorStand) {
                continue;
            }
            // This jump boost is so high that nobody can jump any more
            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, ticks, 6));
            living.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, ticks, 128));
            living.setVelocity(new Vector());
            if (living instanceof Player player) {
                cuts.put(player.getUniqueId(), 5);
                player.sendMessage(ChatColor.RED + "You are in a net! Cut it with a sword or shears.");
            }
        }
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent event) {
        Player player = event.getPlayer();
        Material hand = player.getInventory().getItemInMainHand().getType();
        if (!cuts.containsKey(player.getUniqueId()) || !hand.name().endsWith("_SWORD") && hand != Material.SHEARS) {
            return;
        }
        if (!player.hasPotionEffect(PotionEffectType.JUMP)) {
            cuts.remove(player.getUniqueId());
        } else if (cuts.merge(player.getUniqueId(), -1, Integer::sum) <= 0) {
            cuts.remove(player.getUniqueId());
            player.removePotionEffect(PotionEffectType.SLOW);
            player.removePotionEffect(PotionEffectType.JUMP);
            player.sendMessage(ChatColor.GREEN + "You are free.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cuts.remove(event.getPlayer().getUniqueId());
    }
}
