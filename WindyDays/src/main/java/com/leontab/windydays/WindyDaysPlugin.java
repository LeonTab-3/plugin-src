package com.leontab.windydays;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class WindyDaysPlugin extends JavaPlugin implements Listener {

    private static final String[] NAMES = {"south", "southwest", "west", "northwest", "north", "northeast", "east",
            "southeast"};

    private final Set<Projectile> flying = new HashSet<>();
    private int direction; // Where it blows to, in steps of 45 degrees
    private int strength; // From 0 to 5

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        long time = Math.max(1, getConfig().getInt("minutes", 10)) * 1200L;
        getServer().getScheduler().runTaskTimer(this, () -> {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            set(Math.floorMod(direction + random.nextInt(-1, 2), 8), random.nextInt(6));
        }, 1, time);
        getServer().getScheduler().runTaskTimer(this, this::blow, 2, 2);
    }

    void set(int newDirection, int newStrength) {
        direction = newDirection;
        strength = newStrength;
    }

    /** How much faster something gets in one tick. */
    Vector force(World world) {
        double power = Math.max(0, Math.min(5, getConfig().getDouble("power", 1)));
        if (world.getEnvironment() != World.Environment.NORMAL) {
            return new Vector();
        }
        double angle = Math.toRadians(direction * 45);
        double force = strength * power * (world.hasStorm() ? 2 : 1) * 0.004;
        return new Vector(-Math.sin(angle) * force, 0, Math.cos(angle) * force);
    }

    private void blow() {
        for (Player player : getServer().getOnlinePlayers()) {
            if (player.isGliding()) {
                player.setVelocity(player.getVelocity().add(force(player.getWorld()).multiply(2)));
            }
        }
        flying.removeIf(projectile -> !projectile.isValid() || projectile.getVelocity().lengthSquared() < 0.01);
        for (Projectile projectile : flying) {
            projectile.setVelocity(projectile.getVelocity().add(force(projectile.getWorld())));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof AbstractArrow || event.getEntity() instanceof Snowball) {
            flying.add(event.getEntity());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.AQUA + (strength == 0 ? "There is no wind."
                : "The wind blows to the " + NAMES[direction] + ". Strength: " + strength + " of 5"));
        return true;
    }
}
