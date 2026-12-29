package com.leontab.lightcheck;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class LightCheckPlugin extends JavaPlugin implements Listener {

    private static final int HEIGHT = 4;

    private final Set<UUID> watching = new HashSet<>();
    private int radius;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, Math.min(16, getConfig().getInt("radius", 10)));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> showDarkPlaces(), 20, 20);
    }

    boolean isWatching(Player player) {
        return watching.contains(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can see the flames.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        if (watching.remove(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "The flames are off.");
        } else {
            watching.add(player.getUniqueId());
            player.sendMessage(ChatColor.GREEN + "Monsters can spawn at the flames. Blue flames are only dangerous "
                    + "at night. Use /lightcheck again to turn them off.");
        }
        return true;
    }

    private void showDarkPlaces() {
        for (UUID id : watching) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                showDarkPlaces(player);
            }
        }
    }

    private void showDarkPlaces(Player player) {
        Block middle = player.getLocation().getBlock();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -HEIGHT; y <= HEIGHT; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = middle.getRelative(x, y, z);
                    if (canSpawnAt(block)) {
                        // Only this player sees them
                        player.spawnParticle(block.getLightFromSky() > 7 ? Particle.SOUL_FIRE_FLAME : Particle.FLAME,
                                block.getLocation().add(0.5, 0.2, 0.5), 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    /** Since Minecraft 1.18, monsters only spawn where no block gives any light. */
    static boolean canSpawnAt(Block block) {
        return block.getRelative(BlockFace.DOWN).getType().isOccluding() && isFree(block)
                && isFree(block.getRelative(BlockFace.UP)) && block.getLightFromBlocks() == 0;
    }

    private static boolean isFree(Block block) {
        return !block.isLiquid() && !block.getType().isSolid();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        watching.remove(event.getPlayer().getUniqueId());
    }
}
