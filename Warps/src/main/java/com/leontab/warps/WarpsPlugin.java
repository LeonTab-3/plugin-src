package com.leontab.warps;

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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;

public class WarpsPlugin extends JavaPlugin implements Listener {

    private final Map<String, Warp> warps = new TreeMap<>();
    // Players who are standing still and waiting for their teleport
    private final Map<UUID, BukkitTask> waiting = new HashMap<>();
    private int waitSeconds;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        waitSeconds = Math.max(0, getConfig().getInt("wait-seconds", 3));
        dataFile = new File(getDataFolder(), "warps.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("warp") && args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + (warps.isEmpty() ? "There are no warps yet."
                    : "Warps: " + String.join(", ", warps.keySet())));
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        String name = args[0].toLowerCase(Locale.ROOT);
        if (command.getName().equals("delwarp")) {
            if (warps.remove(name) == null) {
                sender.sendMessage(ChatColor.RED + "There is no warp called " + name + ".");
            } else {
                save();
                sender.sendMessage(ChatColor.GREEN + "Warp " + name + " deleted.");
            }
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can do this.");
        } else if (command.getName().equals("setwarp")) {
            setWarp(player, name);
        } else {
            warp(player, name);
        }
        return true;
    }

    // Shows the names while the player is typing
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String start = args[0].toLowerCase(Locale.ROOT);
        return warps.keySet().stream().filter(name -> name.startsWith(start)).toList();
    }

    private void setWarp(Player player, String name) {
        // Other characters, such as dots, have a meaning in the data file
        if (!name.matches("[a-z0-9_-]{1,16}")) {
            player.sendMessage(ChatColor.RED + "A name has up to 16 letters, digits, - or _.");
            return;
        }
        warps.put(name, Warp.of(player.getLocation()));
        save();
        player.sendMessage(ChatColor.GREEN + "Warp " + name + " saved.");
    }

    private void warp(Player player, String name) {
        Warp warp = warps.get(name);
        if (warp == null || warp.toLocation() == null) {
            player.sendMessage(ChatColor.RED + "There is no warp called " + name + ".");
            return;
        }
        cancelTeleport(player, null);
        if (waitSeconds == 0) {
            teleport(player, name, warp);
            return;
        }
        player.sendMessage(ChatColor.YELLOW + "Do not move for " + waitSeconds + " seconds.");
        waiting.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> {
            waiting.remove(player.getUniqueId());
            teleport(player, name, warp);
        }, waitSeconds * 20L));
    }

    private void teleport(Player player, String name, Warp warp) {
        Location location = warp.toLocation();
        if (location != null && !player.isDead() && player.teleport(location)) {
            player.sendMessage(ChatColor.GREEN + "Welcome to " + name + "!");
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

    private void load() {
        warps.clear();
        YamlConfiguration data = read(dataFile);
        for (String name : data.getKeys(false)) {
            ConfigurationSection warp = data.getConfigurationSection(name);
            warps.put(name, new Warp(warp.getString("world"), warp.getDouble("x"), warp.getDouble("y"),
                    warp.getDouble("z"), (float) warp.getDouble("yaw"), (float) warp.getDouble("pitch")));
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        warps.forEach((name, warp) -> {
            ConfigurationSection section = data.createSection(name);
            section.set("world", warp.world());
            section.set("x", warp.x());
            section.set("y", warp.y());
            section.set("z", warp.z());
            section.set("yaw", warp.yaw());
            section.set("pitch", warp.pitch());
        });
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
