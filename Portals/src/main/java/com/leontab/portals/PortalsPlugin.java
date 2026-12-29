package com.leontab.portals;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Level;

/** A portal is one block. Whoever walks into it comes out of the connected one. */
public class PortalsPlugin extends JavaPlugin implements Listener {

    /** The world is stored by name, because it may be loaded later than this plugin. */
    private record Portal(String world, int x, int y, int z, float yaw, String target) {

        private boolean isAt(Location location) {
            return location.getBlockX() == x && location.getBlockY() == y && location.getBlockZ() == z
                    && location.getWorld().getName().equals(world);
        }

        private Portal withTarget(String newTarget) {
            return new Portal(world, x, y, z, yaw, newTarget);
        }
    }

    private final Map<String, Portal> portals = new TreeMap<>();
    private File dataFile;

    @Override
    public void onEnable() {
        dataFile = new File(getDataFolder(), "portals.yml");
        YamlConfiguration data = read(dataFile);
        portals.clear();
        for (String name : data.getKeys(false)) {
            ConfigurationSection portal = data.getConfigurationSection(name);
            if (portal != null) {
                portals.put(name, new Portal(portal.getString("world", ""), portal.getInt("x"), portal.getInt("y"),
                        portal.getInt("z"), (float) portal.getDouble("yaw"), portal.getString("target")));
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::showParticles, 10, 10);
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        portals.forEach((name, portal) -> {
            data.set(name + ".world", portal.world());
            data.set(name + ".x", portal.x());
            data.set(name + ".y", portal.y());
            data.set(name + ".z", portal.z());
            data.set(name + ".yaw", portal.yaw());
            data.set(name + ".target", portal.target());
        });
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    private void showParticles() {
        for (Portal portal : portals.values()) {
            World world = Bukkit.getWorld(portal.world());
            if (world != null && world.isChunkLoaded(portal.x() >> 4, portal.z() >> 4)) {
                world.spawnParticle(Particle.PORTAL, portal.x() + 0.5, portal.y() + 0.8, portal.z() + 0.5, 15,
                        0.2, 0.5, 0.2, 0.1);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("list") && args.length == 1) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + (portals.isEmpty() ? "There are no portals." : "Portals:"));
            portals.forEach((name, portal) -> sender.sendMessage(ChatColor.YELLOW + name + ChatColor.GRAY
                    + (portal.target() == null ? " (not connected)" : " leads to " + portal.target())));
            return true;
        }
        if (args.length != (action.equals("link") ? 3 : 2) || !action.matches("create|link|delete")) {
            return false;
        }
        String name = args[1].toLowerCase(Locale.ROOT);
        if (action.equals("create")) {
            create(sender, name);
            return true;
        }
        String other = action.equals("link") ? args[2].toLowerCase(Locale.ROOT) : name;
        if (!portals.containsKey(name) || !portals.containsKey(other)) {
            sender.sendMessage(ChatColor.RED + "There is no portal " + (portals.containsKey(name) ? other : name) + ".");
        } else if (action.equals("delete")) {
            portals.remove(name);
            disconnectFrom(name);
            save();
            sender.sendMessage(ChatColor.YELLOW + "The portal " + name + " is gone.");
        } else if (name.equals(other)) {
            sender.sendMessage(ChatColor.RED + "A portal cannot lead to itself.");
        } else {
            // Portals always work in both directions, so old connections end
            disconnectFrom(name);
            disconnectFrom(other);
            portals.computeIfPresent(name, (key, portal) -> portal.withTarget(other));
            portals.computeIfPresent(other, (key, portal) -> portal.withTarget(name));
            save();
            sender.sendMessage(ChatColor.GREEN + name + " and " + other + " are connected.");
        }
        return true;
    }

    private void disconnectFrom(String name) {
        portals.replaceAll((key, portal) -> name.equals(portal.target()) ? portal.withTarget(null) : portal);
    }

    private void create(CommandSender sender, String name) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can create portals.");
            return;
        }
        Location here = player.getLocation();
        if (!name.matches("[a-z0-9_-]{1,20}")) {
            player.sendMessage(ChatColor.RED + "Use up to 20 letters and numbers.");
        } else if (portals.containsKey(name)) {
            player.sendMessage(ChatColor.RED + "There already is a portal " + name + ".");
        } else if (portals.values().stream().anyMatch(portal -> portal.isAt(here))) {
            player.sendMessage(ChatColor.RED + "There already is a portal at this place.");
        } else {
            portals.put(name, new Portal(here.getWorld().getName(), here.getBlockX(), here.getBlockY(),
                    here.getBlockZ(), here.getYaw(), null));
            save();
            player.sendMessage(ChatColor.GREEN + "Portal " + name + " created. Connect it with /portal link " + name
                    + " <other portal>.");
        }
    }

    // Arriving is a teleport and not a movement, so nobody is sent back at once
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || from.getBlock().equals(to.getBlock())) {
            return;
        }
        for (Portal portal : portals.values()) {
            if (portal.isAt(to)) {
                Portal target = portal.target() == null ? null : portals.get(portal.target());
                if (target != null) {
                    // Not inside the event, because the server is still moving the player
                    getServer().getScheduler().runTask(this, () -> travel(event.getPlayer(), target));
                }
                return;
            }
        }
    }

    private void travel(Player player, Portal target) {
        World world = Bukkit.getWorld(target.world());
        if (world == null || !player.isOnline() || player.isDead() || player.isInsideVehicle()) {
            return;
        }
        Location goal = new Location(world, target.x() + 0.5, target.y(), target.z() + 0.5, target.yaw(), 0);
        if (player.teleport(goal)) {
            world.playSound(goal, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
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
