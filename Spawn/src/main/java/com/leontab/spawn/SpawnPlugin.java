package com.leontab.spawn;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class SpawnPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, BukkitTask> waiting = new HashMap<>();
    private File dataFile;
    private YamlConfiguration data;
    private int waitSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        waitSeconds = Math.max(0, getConfig().getInt("wait-seconds", 3));
        dataFile = new File(getDataFolder(), "spawn.yml");
        data = read(dataFile);
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns null if no spawn was set, or if its world is gone. */
    Location getSpawn() {
        World world = Bukkit.getWorld(data.getString("world", ""));
        return world == null ? null : new Location(world, data.getDouble("x"), data.getDouble("y"),
                data.getDouble("z"), (float) data.getDouble("yaw"), (float) data.getDouble("pitch"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
        } else if (command.getName().equals("setspawn")) {
            setSpawn(player);
        } else if (getSpawn() == null) {
            player.sendMessage(ChatColor.RED + "There is no spawn yet.");
        } else if (waitSeconds == 0) {
            player.teleport(getSpawn());
        } else {
            startWaiting(player);
        }
        return true;
    }

    private void setSpawn(Player player) {
        Location here = player.getLocation();
        data.set("world", here.getWorld().getName());
        data.set("x", here.getX());
        data.set("y", here.getY());
        data.set("z", here.getZ());
        data.set("yaw", here.getYaw());
        data.set("pitch", here.getPitch());
        try {
            data.save(dataFile);
            player.sendMessage(ChatColor.GREEN + "This is the spawn now.");
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
            player.sendMessage(ChatColor.RED + "The spawn could not be saved. It is lost after a restart.");
        }
    }

    private void startWaiting(Player player) {
        cancel(player, null);
        player.sendMessage(ChatColor.YELLOW + "Do not move for " + waitSeconds
                + (waitSeconds == 1 ? " second." : " seconds."));
        waiting.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> {
            waiting.remove(player.getUniqueId());
            Location spawn = getSpawn();
            if (spawn != null && !player.isDead()) {
                player.teleport(spawn);
            }
        }, waitSeconds * 20L));
    }

    private void cancel(Player player, String reason) {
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
            cancel(event.getPlayer(), "You moved, so you stay here.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            cancel(player, "You were hurt, so you stay here.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Location spawn = getSpawn();
        if (spawn != null && !event.getPlayer().hasPlayedBefore() && getConfig().getBoolean("first-join", true)) {
            event.getPlayer().teleport(spawn);
        }
    }

    // Early, so that games can still choose another place
    @EventHandler(priority = EventPriority.LOW)
    public void onRespawn(PlayerRespawnEvent event) {
        Location spawn = getSpawn();
        if (spawn != null && !event.isBedSpawn() && !event.isAnchorSpawn() && getConfig().getBoolean("respawn", true)) {
            event.setRespawnLocation(spawn);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancel(event.getPlayer(), null);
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
