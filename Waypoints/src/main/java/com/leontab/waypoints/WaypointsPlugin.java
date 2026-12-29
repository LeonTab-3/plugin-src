package com.leontab.waypoints;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;

public class WaypointsPlugin extends JavaPlugin implements Listener {

    private static final int ARRIVED_DISTANCE = 4;

    /** The world is stored by name, because it may be loaded later than this plugin. */
    private record Waypoint(String world, int x, int y, int z) {
    }

    private record Goal(String name, Waypoint waypoint) {
    }

    private final Map<UUID, Map<String, Waypoint>> waypoints = new HashMap<>();
    private final Map<UUID, Goal> goals = new HashMap<>();
    private File dataFile;
    private int maxWaypoints;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxWaypoints = Math.max(1, getConfig().getInt("max-waypoints", 20));
        dataFile = new File(getDataFolder(), "waypoints.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::showWay, 10, 10);
    }

    private void load() {
        waypoints.clear();
        YamlConfiguration data = read(dataFile);
        for (String player : data.getKeys(false)) {
            ConfigurationSection saved = data.getConfigurationSection(player);
            Map<String, Waypoint> own = new TreeMap<>();
            for (String name : saved.getKeys(false)) {
                own.put(name, new Waypoint(saved.getString(name + ".world", ""), saved.getInt(name + ".x"),
                        saved.getInt(name + ".y"), saved.getInt(name + ".z")));
            }
            waypoints.put(UUID.fromString(player), own);
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        waypoints.forEach((player, own) -> own.forEach((name, waypoint) -> {
            String path = player + "." + name;
            data.set(path + ".world", waypoint.world());
            data.set(path + ".x", waypoint.x());
            data.set(path + ".y", waypoint.y());
            data.set(path + ".z", waypoint.z());
        }));
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have waypoints.");
            return true;
        }
        Map<String, Waypoint> own = waypoints.computeIfAbsent(player.getUniqueId(), id -> new TreeMap<>());
        if (args.length == 0) {
            list(player, own);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("stop") && args.length == 1) {
            player.sendMessage(goals.remove(player.getUniqueId()) == null
                    ? ChatColor.RED + "You are not looking for a waypoint." : ChatColor.YELLOW + "The arrow is off.");
            return true;
        }
        if (args.length != 2 || !action.matches("add|go|delete")) {
            return false;
        }
        String name = args[1].toLowerCase(Locale.ROOT);
        if (action.equals("add")) {
            add(player, own, name);
        } else if (!own.containsKey(name)) {
            player.sendMessage(ChatColor.RED + "You have no waypoint " + name + ".");
        } else if (action.equals("go")) {
            goals.put(player.getUniqueId(), new Goal(name, own.get(name)));
            player.sendMessage(ChatColor.GREEN + "Follow the arrow above your items.");
        } else {
            own.remove(name);
            goals.computeIfPresent(player.getUniqueId(), (id, goal) -> goal.name().equals(name) ? null : goal);
            save();
            player.sendMessage(ChatColor.YELLOW + "Waypoint " + name + " deleted.");
        }
        return true;
    }

    private static void list(Player player, Map<String, Waypoint> own) {
        player.sendMessage(ChatColor.GOLD + (own.isEmpty() ? "You have no waypoints. Save this place with "
                + "/waypoint add <name>." : "Your waypoints:"));
        own.forEach((name, waypoint) -> player.sendMessage(ChatColor.YELLOW + name + ChatColor.GRAY + ": x "
                + waypoint.x() + ", y " + waypoint.y() + ", z " + waypoint.z() + " in " + waypoint.world()));
    }

    private void add(Player player, Map<String, Waypoint> own, String name) {
        if (!name.matches("[a-z0-9_-]{1,20}")) {
            player.sendMessage(ChatColor.RED + "Use up to 20 letters and numbers.");
        } else if (own.containsKey(name)) {
            player.sendMessage(ChatColor.RED + "You already have a waypoint " + name + ".");
        } else if (own.size() >= maxWaypoints) {
            player.sendMessage(ChatColor.RED + "You can have " + maxWaypoints + " waypoints.");
        } else {
            Location here = player.getLocation();
            own.put(name, new Waypoint(here.getWorld().getName(), here.getBlockX(), here.getBlockY(),
                    here.getBlockZ()));
            save();
            player.sendMessage(ChatColor.GREEN + "Waypoint " + name + " saved. Find it with /waypoint go " + name + ".");
        }
    }

    private void showWay() {
        // A copy, because arriving removes the goal
        for (UUID id : Map.copyOf(goals).keySet()) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                showWay(player, goals.get(id));
            }
        }
    }

    private void showWay(Player player, Goal goal) {
        Location here = player.getLocation();
        Waypoint waypoint = goal.waypoint();
        String text;
        if (!here.getWorld().getName().equals(waypoint.world())) {
            text = goal.name() + " is in " + waypoint.world();
        } else {
            double x = waypoint.x() + 0.5 - here.getX();
            double z = waypoint.z() + 0.5 - here.getZ();
            long distance = Math.round(Math.hypot(x, z));
            if (distance <= ARRIVED_DISTANCE) {
                goals.remove(player.getUniqueId());
                player.sendMessage(ChatColor.GREEN + "You arrived at " + goal.name() + ".");
                return;
            }
            text = Compass.arrow(x, z, here.getYaw()) + " " + goal.name() + " (" + distance + " blocks)";
        }
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.GOLD + text));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        goals.remove(event.getPlayer().getUniqueId());
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
