package com.leontab.playerwarps;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class PlayerWarpsPlugin extends JavaPlugin {

    private DataFile data; // "<name>.owner|by|place|visits"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "warps.yml");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this.");
            return true;
        }
        if (args.length == 0) {
            show(player);
            return true;
        }
        String name = args[args.length - 1].toLowerCase(Locale.ROOT);
        if (args.length == 1) {
            visit(player, name);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("create")) {
            create(player, name);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("delete")) {
            boolean isOwner = player.getUniqueId().toString().equals(data.yaml.getString(name + ".owner"));
            if (!data.yaml.contains(name) || !isOwner && !player.hasPermission("playerwarps.delete")) {
                player.sendMessage(ChatColor.RED + "This is not your place.");
            } else {
                data.yaml.set(name, null);
                data.save();
                player.sendMessage(ChatColor.YELLOW + name + " is closed.");
            }
        } else {
            return false;
        }
        return true;
    }

    private void show(Player player) {
        List<String> names = new ArrayList<>(data.yaml.getKeys(false));
        names.sort(Comparator.comparingInt((String name) -> data.yaml.getInt(name + ".visits")).reversed());
        player.sendMessage(ChatColor.GOLD + (names.isEmpty() ? "There are no places." : "Places to visit:"));
        names.stream().limit(15).forEach(name -> player.sendMessage(ChatColor.YELLOW + name + ChatColor.GRAY + " by "
                + data.yaml.getString(name + ".by") + ", " + data.yaml.getInt(name + ".visits") + " visitors"));
    }

    private void create(Player player, String name) {
        String id = player.getUniqueId().toString();
        long own = data.yaml.getKeys(false).stream().filter(key -> id.equals(data.yaml.getString(key + ".owner")))
                .count();
        int most = Math.max(1, getConfig().getInt("most", 3));
        // The words of the command cannot be names, or nobody could visit them
        if (!name.matches("[a-z0-9_-]{2,16}") || name.equals("create") || name.equals("delete")) {
            player.sendMessage(ChatColor.RED + "Use 2 to 16 letters and numbers for the name.");
        } else if (data.yaml.contains(name)) {
            player.sendMessage(ChatColor.RED + "This name is taken.");
        } else if (own >= most) {
            player.sendMessage(ChatColor.RED + "You already have " + most + " places.");
        } else if (Diamonds.take(player, Math.max(0, getConfig().getInt("price", 5)))) {
            data.yaml.set(name + ".owner", id);
            data.yaml.set(name + ".by", player.getName());
            data.yaml.set(name + ".place", write(player.getLocation()));
            data.save();
            getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " opened " + name + ": /pwarp " + name);
        }
    }

    /** As a text, because a Location in the file is lost when its world is loaded later than this plugin. */
    static String write(Location place) {
        return place.getX() + ";" + place.getY() + ";" + place.getZ() + ";" + place.getYaw() + ";" + place.getPitch()
                + ";" + place.getWorld().getName();
    }

    /** Older versions saved a Location. */
    static Location read(Object saved) {
        if (!(saved instanceof String text)) {
            return saved instanceof Location place && place.isWorldLoaded() ? place : null;
        }
        String[] parts = text.split(";", 6);
        World world = Bukkit.getWorld(parts[5]);
        return world == null ? null : new Location(world, Double.parseDouble(parts[0]), Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]), Float.parseFloat(parts[3]), Float.parseFloat(parts[4]));
    }

    private void visit(Player player, String name) {
        Location place = read(data.yaml.get(name + ".place"));
        if (place == null) {
            player.sendMessage(ChatColor.RED + "There is no place called " + name + ".");
            return;
        }
        Block feet = place.getBlock();
        boolean isSafe = !feet.getType().isSolid() && !feet.getRelative(BlockFace.UP).getType().isSolid();
        // Falling and burning are the usual traps
        for (int down = 0; down <= 3 && isSafe; down++) {
            Material type = feet.getRelative(0, -down, 0).getType();
            if (type == Material.LAVA || type == Material.FIRE || type == Material.MAGMA_BLOCK) {
                isSafe = false;
            } else if (type.isSolid() || type == Material.WATER) {
                break;
            } else if (down == 3) {
                isSafe = false;
            }
        }
        if (!isSafe) {
            player.sendMessage(ChatColor.RED + "This place is not safe right now.");
            return;
        }
        player.teleport(place);
        player.sendMessage(ChatColor.GREEN + "Welcome to " + name + ".");
        if (!player.getUniqueId().toString().equals(data.yaml.getString(name + ".owner"))) {
            data.yaml.set(name + ".visits", data.yaml.getInt(name + ".visits") + 1);
            data.save();
        }
    }
}
