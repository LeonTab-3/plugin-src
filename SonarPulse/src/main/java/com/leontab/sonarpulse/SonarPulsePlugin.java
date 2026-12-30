package com.leontab.sonarpulse;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

public class SonarPulsePlugin extends JavaPlugin {

    private SpecialItem sonar;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sonar = new SpecialItem(this, "sonar", Material.ECHO_SHARD, "Sonar device", "Sees through walls")
                .craftedFrom(1, " A ", "ABA", " A ", Map.of('A', Material.AMETHYST_SHARD, 'B', Material.BELL));
        new RightClick(this, sonar, getConfig().getDouble("cooldown", 20), this::pulse);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return sonar.give(sender, args);
    }

    private void pulse(Player player) {
        double radius = Math.max(1, Math.min(100, getConfig().getDouble("radius", 40)));
        int ticks = Math.max(1, Math.min(60, getConfig().getInt("seconds", 8))) * 20;
        Map<String, Integer> found = new TreeMap<>();
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            // Players are not shown, that would be unfair
            if (entity instanceof Mob mob) {
                mob.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, ticks, 0));
                found.merge(entity.getType().name().toLowerCase(Locale.ROOT).replace('_', ' '), 1, Integer::sum);
            }
        }
        player.playSound(player.getLocation(), Sound.BLOCK_BELL_RESONATE, 1, 1.4f);
        StringJoiner text = new StringJoiner(", ");
        found.forEach((name, count) -> text.add(count + "x " + name));
        player.sendMessage(ChatColor.DARK_AQUA + (found.isEmpty() ? "Nothing moves around you." : "Around you: "
                + text));
    }
}
