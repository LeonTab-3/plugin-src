package com.leontab.tornado;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TornadoPlugin extends JavaPlugin {

    private Location eye; // Null without a tornado
    private Vector way;
    private int ticksLeft;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, this::tick, 2, 2);
        getServer().getScheduler().runTaskTimer(this, () -> {
            List<Player> players = new ArrayList<>(getServer().getOnlinePlayers());
            ThreadLocalRandom random = ThreadLocalRandom.current();
            if (eye == null && !players.isEmpty() && random.nextDouble(100) < getConfig().getDouble("chance", 2)) {
                Player player = players.get(random.nextInt(players.size()));
                if (player.getWorld().isThundering()) {
                    start(player.getLocation().add(random.nextInt(-40, 41), 0, random.nextInt(-40, 41)));
                }
            }
        }, 1200, 1200);
    }

    void start(Location place) {
        eye = place.clone();
        eye.setY(place.getWorld().getHighestBlockYAt(place.getBlockX(), place.getBlockZ()) + 1);
        way = new Vector(0.3, 0, 0).rotateAroundY(ThreadLocalRandom.current().nextDouble(Math.PI * 2));
        ticksLeft = Math.max(5, Math.min(600, getConfig().getInt("seconds", 60))) * 20;
        getServer().broadcastMessage(ChatColor.RED + "A tornado! Find a cave or run.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            sender.sendMessage(eye == null ? ChatColor.RED + "There is no tornado."
                    : ChatColor.GREEN + "The air is calm again.");
            eye = null;
        } else if (args.length != 0) {
            return false;
        } else if (sender instanceof Player player) {
            start(player.getLocation());
        } else {
            sender.sendMessage("Only players can do that.");
        }
        return true;
    }

    private void tick() {
        if (eye == null) {
            return;
        }
        ticksLeft -= 2;
        eye.add(way);
        World world = eye.getWorld();
        if (ticksLeft <= 0 || !world.isChunkLoaded(eye.getBlockX() >> 4, eye.getBlockZ() >> 4)) {
            eye = null;
            return;
        }
        eye.setY(world.getHighestBlockYAt(eye.getBlockX(), eye.getBlockZ()) + 1);
        way.rotateAroundY(ThreadLocalRandom.current().nextDouble(-0.15, 0.15));
        for (int height = 0; height < 20; height++) {
            double angle = ticksLeft / 3.0 + height * 0.6;
            double radius = 0.5 + height * 0.3;
            world.spawnParticle(Particle.CLOUD, eye.getX() + Math.cos(angle) * radius, eye.getY() + height,
                    eye.getZ() + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
        }
        pull(world);
    }

    private void pull(World world) {
        double radius = Math.max(1, Math.min(30, getConfig().getDouble("radius", 7)));
        double power = Math.max(0, Math.min(4, getConfig().getDouble("power", 1.2)));
        for (Entity entity : world.getNearbyEntities(eye, radius, 20, radius)) {
            boolean isMovable = entity instanceof LivingEntity && !(entity instanceof ArmorStand)
                    || entity instanceof Item;
            if (!isMovable || entity instanceof Player player && (player.isFlying()
                    || player.getGameMode() == GameMode.SPECTATOR)) {
                continue;
            }
            entity.setVelocity(force(eye.toVector(), entity.getLocation().toVector(), power));
            entity.setFallDistance(-20); // A soft landing
        }
    }

    /** Around the middle, a little towards it, and upwards. */
    static Vector force(Vector middle, Vector place, double power) {
        Vector in = middle.clone().subtract(place).setY(0);
        if (in.lengthSquared() < 0.01) {
            return new Vector(0, power, 0);
        }
        in.normalize();
        Vector around = new Vector(-in.getZ(), 0, in.getX());
        return around.multiply(0.6 * power).add(in.multiply(0.3 * power)).setY(0.45 * power);
    }
}
