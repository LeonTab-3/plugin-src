package com.leontab.nearcommand;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.Comparator;
import java.util.List;

public class NearCommandPlugin extends JavaPlugin {

    private static final String[] DIRECTIONS = {"south", "southwest", "west", "northwest", "north", "northeast",
            "east", "southeast"};

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    static String direction(Location from, Location to) {
        double angle = Math.toDegrees(Math.atan2(from.getX() - to.getX(), to.getZ() - from.getZ()));
        return DIRECTIONS[Math.floorMod(Math.round(angle / 45), 8)];
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The console is nowhere.");
            return true;
        }
        if (args.length > 1 || args.length == 1 && !args[0].matches("[1-9][0-9]{0,4}")) {
            return false;
        }
        double limit = args.length == 1 ? Integer.parseInt(args[0]) : getConfig().getDouble("distance", 200);
        List<Player> near = player.getWorld().getPlayers().stream()
                .filter(other -> !other.equals(player) && player.canSee(other) && !other.isSneaking()
                        && !other.hasPotionEffect(PotionEffectType.INVISIBILITY)
                        && other.getGameMode() != GameMode.SPECTATOR
                        && other.getLocation().distance(player.getLocation()) <= limit)
                .sorted(Comparator.comparingDouble(other -> other.getLocation().distance(player.getLocation())))
                .toList();
        player.sendMessage(ChatColor.GOLD + (near.isEmpty() ? "Nobody is near." : "Near you:"));
        for (Player other : near) {
            player.sendMessage(ChatColor.YELLOW + other.getName() + ": " + ChatColor.WHITE
                    + Math.round(other.getLocation().distance(player.getLocation())) + " blocks "
                    + direction(player.getLocation(), other.getLocation()));
        }
        return true;
    }
}
