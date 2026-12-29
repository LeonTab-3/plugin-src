package com.leontab.homes;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;

public class HomesPlugin extends JavaPlugin implements Listener {

    private static final String DEFAULT_NAME = "home";

    private final Map<UUID, Map<String, Home>> homes = new HashMap<>();
    // Players who are standing still and waiting for their teleport
    private final Map<UUID, BukkitTask> waiting = new HashMap<>();
    private File dataFile;
    private int maxHomes;
    private int waitSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxHomes = Math.max(1, getConfig().getInt("max-homes", 3));
        waitSeconds = Math.max(0, getConfig().getInt("wait-seconds", 3));
        dataFile = new File(getDataFolder(), "homes.yml");
        loadHomes();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have homes.");
            return true;
        }
        if (args.length > 1 || (command.getName().equals("delhome") && args.length != 1)) {
            return false;
        }
        String name = args.length == 1 ? args[0].toLowerCase(Locale.ROOT) : DEFAULT_NAME;
        switch (command.getName()) {
            case "sethome" -> setHome(player, name);
            case "home" -> goHome(player, name);
            case "delhome" -> deleteHome(player, name);
            default -> listHomes(player);
        }
        return true;
    }

    private Map<String, Home> homesOf(Player player) {
        return homes.getOrDefault(player.getUniqueId(), Map.of());
    }

    private void setHome(Player player, String name) {
        // Other characters, such as dots, have a meaning in the data file
        if (!name.matches("[a-z0-9_-]{1,16}")) {
            player.sendMessage(ChatColor.RED + "A name has up to 16 letters, digits, - or _.");
            return;
        }
        Map<String, Home> own = homesOf(player);
        if (!own.containsKey(name) && own.size() >= maxHomes && !player.hasPermission("homes.unlimited")) {
            player.sendMessage(ChatColor.RED + "You already have " + maxHomes + " homes. Delete one with /delhome.");
            return;
        }
        homes.computeIfAbsent(player.getUniqueId(), id -> new TreeMap<>()).put(name, Home.of(player.getLocation()));
        saveHomes();
        player.sendMessage(ChatColor.GREEN + "Home " + name + " saved.");
    }

    private void deleteHome(Player player, String name) {
        if (!homesOf(player).containsKey(name)) {
            player.sendMessage(ChatColor.RED + "You have no home called " + name + ".");
            return;
        }
        homes.get(player.getUniqueId()).remove(name);
        saveHomes();
        player.sendMessage(ChatColor.GREEN + "Home " + name + " deleted.");
    }

    private void listHomes(Player player) {
        Map<String, Home> own = homesOf(player);
        player.sendMessage(ChatColor.YELLOW + (own.isEmpty() ? "You have no homes yet. Use /sethome."
                : "Your homes: " + String.join(", ", own.keySet())));
    }

    private void goHome(Player player, String name) {
        Home home = homesOf(player).get(name);
        if (home == null) {
            player.sendMessage(ChatColor.RED + "You have no home called " + name + ".");
            return;
        }
        if (home.toLocation() == null) {
            player.sendMessage(ChatColor.RED + "The world of this home does not exist right now.");
            return;
        }
        cancelTeleport(player, null);
        if (waitSeconds == 0) {
            teleport(player, home);
            return;
        }
        player.sendMessage(ChatColor.YELLOW + "Do not move for " + waitSeconds + " seconds.");
        waiting.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> {
            waiting.remove(player.getUniqueId());
            teleport(player, home);
        }, waitSeconds * 20L));
    }

    private void teleport(Player player, Home home) {
        Location location = home.toLocation();
        if (location != null && !player.isDead() && player.teleport(location)) {
            player.sendMessage(ChatColor.GREEN + "Welcome home!");
        }
    }

    private void cancelTeleport(Player player, String reason) {
        BukkitTask task = waiting.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            if (reason != null) {
                player.sendMessage(ChatColor.RED + reason);
            }
        }
    }

    // Looking around is fine, walking is not
    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!waiting.isEmpty() && event.getTo() != null
                && !event.getFrom().toVector().equals(event.getTo().toVector())) {
            cancelTeleport(event.getPlayer(), "You moved, so you stay here.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            cancelTeleport(player, "You were hurt, so you stay here.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancelTeleport(event.getPlayer(), null);
    }

    private void loadHomes() {
        homes.clear();
        YamlConfiguration data = read(dataFile);
        for (String id : data.getKeys(false)) {
            ConfigurationSection player = data.getConfigurationSection(id);
            Map<String, Home> own = new TreeMap<>();
            for (String name : player.getKeys(false)) {
                ConfigurationSection home = player.getConfigurationSection(name);
                own.put(name, new Home(home.getString("world"), home.getDouble("x"), home.getDouble("y"),
                        home.getDouble("z"), (float) home.getDouble("yaw"), (float) home.getDouble("pitch")));
            }
            homes.put(UUID.fromString(id), own);
        }
    }

    private void saveHomes() {
        YamlConfiguration data = new YamlConfiguration();
        homes.forEach((id, own) -> own.forEach((name, home) -> {
            String path = id + "." + name + ".";
            data.set(path + "world", home.world());
            data.set(path + "x", home.x());
            data.set(path + "y", home.y());
            data.set(path + "z", home.z());
            data.set(path + "yaw", home.yaw());
            data.set(path + "pitch", home.pitch());
        }));
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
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
