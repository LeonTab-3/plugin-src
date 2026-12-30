package com.leontab.energydrink;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Map;

public class EnergyDrinkPlugin extends JavaPlugin implements Listener {

    private SpecialItem drink;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        drink = new SpecialItem(this, "energydrink", Material.HONEY_BOTTLE, "Energy drink", "Fast now, tired later")
                .craftedFrom(2, " S ", " G ", " W ", Map.of('S', Material.SUGAR, 'G', Material.GLOWSTONE_DUST, 'W',
                        Material.WATER_BUCKET));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return drink.give(sender, args);
    }

    private int ticks(String name, int usual) {
        return Math.max(1, Math.min(3600, getConfig().getInt(name, usual))) * 20;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrink(PlayerItemConsumeEvent event) {
        if (!drink.is(event.getItem())) {
            return;
        }
        Player player = event.getPlayer();
        int ticks = ticks("seconds", 30);
        for (PotionEffectType type : List.of(PotionEffectType.SPEED, PotionEffectType.FAST_DIGGING,
                PotionEffectType.JUMP)) {
            player.addPotionEffect(new PotionEffect(type, ticks, 1));
        }
        getServer().getScheduler().runTaskLater(this, () -> {
            // Another drink in the meantime keeps the player awake
            if (player.isOnline() && !player.hasPotionEffect(PotionEffectType.SPEED)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, ticks("tired-seconds", 15), 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, ticks("tired-seconds", 15), 0));
                player.sendMessage(ChatColor.GRAY + "You are tired now.");
            }
        }, ticks + 2);
    }
}
