package com.leontab.fireflies;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class FirefliesPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                World world = player.getWorld();
                if (world.getEnvironment() == World.Environment.NORMAL && isDark(world.getTime())
                        && !world.hasStorm()) {
                    show(player);
                }
            }
        }, 20, 20);
    }

    static boolean isDark(long time) {
        return time > 13_000 && time < 23_000;
    }

    static boolean isMeadow(Material ground) {
        return ground == Material.GRASS_BLOCK || ground == Material.MOSS_BLOCK || ground == Material.PODZOL
                || ground == Material.MUD;
    }

    private void show(Player player) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int amount = Math.max(0, Math.min(100, getConfig().getInt("amount", 6)));
        for (int i = 0; i < amount; i++) {
            Location place = player.getLocation().add(random.nextInt(-12, 13), 0, random.nextInt(-12, 13));
            Block ground = place.getWorld().getHighestBlockAt(place);
            // Only where it is not far above or below
            if (isMeadow(ground.getType()) && Math.abs(ground.getY() - player.getLocation().getY()) < 10) {
                place.setY(ground.getY() + 1.5 + random.nextDouble(2));
                player.spawnParticle(Particle.END_ROD, place, 1, 0.3, 0.3, 0.3, 0.01);
            }
        }
        if (getConfig().getBoolean("northern-lights", true)
                && player.getLocation().getBlock().getTemperature() < 0.15) {
            double x = random.nextDouble(-60, 60);
            for (int step = 0; step < 20; step++) {
                Location place = player.getLocation().add(x + Math.sin(step / 3.0) * 6, 50, step * 4 - 40);
                player.spawnParticle(Particle.REDSTONE, place, 4, 1, 4, 1, 0,
                        new Particle.DustOptions(Color.fromRGB(60, 255 - step * 6, 120 + step * 6), 4), true);
            }
        }
    }
}
