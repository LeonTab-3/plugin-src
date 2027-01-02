package com.leontab.fullmoon;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class FullMoonPlugin extends JavaPlugin implements Listener {

    private static final String[] PHASES = {"full moon", "waning gibbous", "last quarter", "waning crescent",
            "new moon", "waxing crescent", "first quarter", "waxing gibbous"};

    private boolean wasFull;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> check(getServer().getWorlds().get(0)), 100, 100);
    }

    /** The game shows the full moon in the first of every eight nights. */
    static int phase(World world) {
        return (int) (world.getFullTime() / 24_000 % 8);
    }

    static boolean isFullMoon(World world) {
        long time = world.getFullTime() % 24_000;
        return world.getEnvironment() == World.Environment.NORMAL && phase(world) == 0 && time >= 13_000
                && time < 23_000;
    }

    void check(World world) {
        boolean isFull = isFullMoon(world);
        if (isFull && !wasFull) {
            for (Player player : world.getPlayers()) {
                player.sendMessage(ChatColor.GRAY + "The full moon rises. Somewhere a wolf howls.");
                player.playSound(player.getLocation(), Sound.ENTITY_WOLF_AMBIENT, 1, 0.5f);
            }
        }
        wasFull = isFull;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGrow(BlockGrowEvent event) {
        if (!(event.getNewState().getBlockData() instanceof Ageable plant) || !isFullMoon(event.getBlock().getWorld())
                || plant.getAge() >= plant.getMaximumAge()
                || ThreadLocalRandom.current().nextDouble(100) >= getConfig().getDouble("plants", 100)) {
            return;
        }
        plant.setAge(plant.getAge() + 1);
        event.getNewState().setBlockData(plant);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        boolean isUndead = event.getDamager() instanceof Zombie || event.getDamager() instanceof AbstractSkeleton;
        if (isUndead && isFullMoon(event.getEntity().getWorld())) {
            event.setDamage(event.getDamage() * (1 + Math.max(0, getConfig().getDouble("undead", 30)) / 100));
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        World world = sender instanceof Player player ? player.getWorld() : getServer().getWorlds().get(0);
        int phase = phase(world);
        sender.sendMessage(ChatColor.GRAY + "Tonight: " + PHASES[phase] + ". "
                + (phase == 0 ? "" : "The next full moon is in " + (8 - phase) + " nights."));
        return true;
    }
}
