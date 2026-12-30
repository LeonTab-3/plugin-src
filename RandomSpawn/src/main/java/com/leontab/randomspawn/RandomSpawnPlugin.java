package com.leontab.randomspawn;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class RandomSpawnPlugin extends JavaPlugin implements Listener {

    private static final int TRIES = 20;

    private Location next; // Always one place is ready

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTask(this, this::search);
    }

    void search() {
        World world = getServer().getWorlds().get(0);
        int radius = Math.max(10, Math.min(100_000, getConfig().getInt("radius", 1000)));
        ThreadLocalRandom random = ThreadLocalRandom.current();
        next = null;
        for (int i = 0; i < TRIES && next == null; i++) {
            Location middle = world.getSpawnLocation();
            int x = middle.getBlockX() + random.nextInt(-radius, radius + 1);
            int z = middle.getBlockZ() + random.nextInt(-radius, radius + 1);
            Block ground = world.getHighestBlockAt(x, z);
            // Not into the sea, onto trees or into cactuses
            if (ground.getType().isSolid() && ground.getType() != Material.CACTUS
                    && ground.getType() != Material.MAGMA_BLOCK && !ground.getType().name().endsWith("_LEAVES")
                    && world.getWorldBorder().isInside(ground.getLocation())) {
                next = ground.getLocation().add(0.5, 1, 0.5);
            }
        }
    }

    /** Returns the place and looks for another one. */
    private Location take() {
        Location place = next;
        getServer().getScheduler().runTask(this, this::search);
        return place;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPlayedBefore() && next != null && getConfig().getBoolean("first-join", true)) {
            player.teleport(take());
            player.sendMessage(ChatColor.GREEN + "Your adventure begins here!");
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onRespawn(PlayerRespawnEvent event) {
        boolean isDeath = event.getRespawnReason() == PlayerRespawnEvent.RespawnReason.DEATH;
        if (isDeath && !event.isBedSpawn() && !event.isAnchorSpawn() && next != null
                && getConfig().getBoolean("death", false)) {
            event.setRespawnLocation(take());
        }
    }
}
