package com.leontab.frostsword;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FrostSwordPlugin extends JavaPlugin implements Listener {

    private static final int HITS_TO_FREEZE = 4;
    private static final long FORGET_MILLIS = 6000;

    private record Cold(int hits, long time) {
    }

    private final Map<UUID, Cold> cold = new HashMap<>();
    private SpecialItem sword;

    @Override
    public void onEnable() {
        sword = new SpecialItem(this, "frostsword", Material.DIAMOND_SWORD, "Frost sword", "Slows down who you hit",
                "Four quick hits freeze them").craftedFrom(1, " I ", "ISI", " I ", Map.of('I', Material.BLUE_ICE, 'S',
                Material.DIAMOND_SWORD));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return sword.give(sender, args);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity enemy)
                || !sword.is(player.getInventory().getItemInMainHand())) {
            return;
        }
        long now = System.currentTimeMillis();
        cold.values().removeIf(old -> now - old.time() > FORGET_MILLIS);
        Cold before = cold.get(enemy.getUniqueId());
        int hits = before == null ? 1 : before.hits() + 1;
        if (hits >= HITS_TO_FREEZE) {
            cold.remove(enemy.getUniqueId());
            enemy.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 40, 9));
            enemy.getWorld().playSound(enemy.getLocation(), Sound.BLOCK_GLASS_BREAK, 1, 0.7f);
        } else {
            cold.put(enemy.getUniqueId(), new Cold(hits, now));
            enemy.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, hits - 1));
        }
    }
}
