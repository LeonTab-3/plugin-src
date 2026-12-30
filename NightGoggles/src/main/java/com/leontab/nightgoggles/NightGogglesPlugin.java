package com.leontab.nightgoggles;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;

public class NightGogglesPlugin extends JavaPlugin {

    private static final int CHECK_TICKS = 20;
    // Below ten seconds the screen begins to flicker
    private static final int DURATION = 260;

    private SpecialItem goggles;

    @Override
    public void onEnable() {
        goggles = new SpecialItem(this, "goggles", Material.LEATHER_HELMET, "Night goggles", "See in the dark")
                .craftedFrom(1, " I ", "GHG", "   ", Map.of('I', Material.GLOW_INK_SAC, 'G', Material.TINTED_GLASS,
                        'H', Material.LEATHER_HELMET));
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check),
                CHECK_TICKS, CHECK_TICKS);
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(this::removeOwn);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return goggles.give(sender, args);
    }

    private void check(Player player) {
        if (goggles.is(player.getInventory().getHelmet())) {
            PotionEffect effect = player.getPotionEffect(PotionEffectType.NIGHT_VISION);
            // A real potion may last longer
            if (effect == null || effect.getDuration() <= DURATION) {
                player.addPotionEffect(
                        new PotionEffect(PotionEffectType.NIGHT_VISION, DURATION, 0, true, false, false));
            }
        } else {
            removeOwn(player);
        }
    }

    /** Potions and beacons show particles or an icon, only our effect has neither. */
    private void removeOwn(Player player) {
        PotionEffect effect = player.getPotionEffect(PotionEffectType.NIGHT_VISION);
        if (effect != null && effect.getDuration() <= DURATION && !effect.hasParticles() && !effect.hasIcon()) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
    }
}
