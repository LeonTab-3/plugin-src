package com.leontab.slimefinder;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class SlimeFinderPlugin extends JavaPlugin {

    private int radius;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, Math.min(8, getConfig().getInt("radius", 4)));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can look for slimes.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        World world = player.getWorld();
        if (world.getEnvironment() != World.Environment.NORMAL) {
            player.sendMessage(ChatColor.RED + "There are only slime chunks in the overworld.");
            return true;
        }
        Location location = player.getLocation();
        // Loading chunks only for the map would slow down the server, so the map leaves them out
        drawMap(location.getBlockX() >> 4, location.getBlockZ() >> 4, radius,
                (x, z) -> world.isChunkLoaded(x, z) ? world.getChunkAt(x, z).isSlimeChunk() : null)
                .forEach(player::sendMessage);
        return true;
    }

    /** The function returns whether slimes spawn in a chunk, or null if that is not known. */
    static List<String> drawMap(int middleX, int middleZ, int radius, BiFunction<Integer, Integer, Boolean> slimes) {
        List<String> lines = new ArrayList<>();
        lines.add(ChatColor.GOLD + "Slime chunks around you, north is up:");
        // From north to south and from west to east, like on a map
        for (int z = middleZ - radius; z <= middleZ + radius; z++) {
            StringBuilder line = new StringBuilder();
            for (int x = middleX - radius; x <= middleX + radius; x++) {
                Boolean slime = slimes.apply(x, z);
                line.append(slime == null ? ChatColor.DARK_GRAY : slime ? ChatColor.GREEN : ChatColor.GRAY)
                        .append(x == middleX && z == middleZ ? '\u25c6' : '\u2588');
            }
            lines.add(line.toString());
        }
        Boolean here = slimes.apply(middleX, middleZ);
        lines.add(Boolean.TRUE.equals(here)
                ? ChatColor.GREEN + "You are in a slime chunk. Slimes spawn here below height 40."
                : ChatColor.YELLOW + "You are not in a slime chunk. Green chunks are slime chunks.");
        return lines;
    }
}
