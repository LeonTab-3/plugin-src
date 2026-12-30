package com.leontab.umbrella;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;

public class UmbrellaPlugin extends JavaPlugin implements Listener {

    private SpecialItem umbrella;

    @Override
    public void onEnable() {
        umbrella = new SpecialItem(this, "umbrella", Material.BLAZE_ROD, "Umbrella", "Hold it to float down")
                .craftedFrom(1, "WWW", " S ", " S ", Map.of('W', Material.RED_WOOL, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 5, 5);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return umbrella.give(sender, args);
    }

    private boolean holdsIt(Player player) {
        return umbrella.is(player.getInventory().getItemInMainHand())
                || umbrella.is(player.getInventory().getItemInOffHand());
    }

    private void tick() {
        for (Player player : getServer().getOnlinePlayers()) {
            if (!holdsIt(player)) {
                continue;
            }
            // Short, so it ends soon after the umbrella is put away
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 15, 0, true, false));
            if (player.getWorld().hasStorm() && player.getFireTicks() <= 0 && player.getWorld().getTime() % 40 < 5) {
                player.playSound(player.getLocation(), Sound.WEATHER_RAIN_ABOVE, 0.2f, 1.8f);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.LIGHTNING && event.getEntity() instanceof Player player
                && holdsIt(player)) {
            event.setCancelled(true);
        }
    }
}
