package com.leontab.phantomoff;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;

public class PhantomOffPlugin extends JavaPlugin implements Listener {

    private static final double SPAWN_DISTANCE = 48;

    private Toggle toggle;

    @Override
    public void onEnable() {
        toggle = new Toggle(this, true);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "The attack of phantoms");
    }

    /** Phantoms appear above one player. Without anybody near who wants them they do not come. */
    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        if (event.getEntityType() != EntityType.PHANTOM
                || event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL) {
            return;
        }
        Player closest = event.getLocation().getWorld().getPlayers().stream()
                .min(Comparator.comparingDouble(player -> player.getLocation().distanceSquared(event.getLocation())))
                .orElse(null);
        if (closest != null && !toggle.isOn(closest)
                && closest.getLocation().distance(event.getLocation()) <= SPAWN_DISTANCE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetEvent event) {
        if (event.getEntityType() == EntityType.PHANTOM && event.getTarget() instanceof Player player
                && !toggle.isOn(player)) {
            event.setCancelled(true);
        }
    }
}
