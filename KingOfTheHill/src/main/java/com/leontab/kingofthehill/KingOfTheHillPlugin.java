package com.leontab.kingofthehill;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class KingOfTheHillPlugin extends JavaPlugin implements Listener {

    private static final int HEIGHT = 5; // Blocks above and below the center that still count

    private final List<ItemStack> rewards = new ArrayList<>();
    private final Map<UUID, Integer> heldSeconds = new HashMap<>();
    private File hillFile;
    private double radius;
    private int holdSeconds;
    private int maxSeconds;
    private int minPlayers;

    // The world is stored by name, because it may be loaded later than this plugin
    private String hillWorld;
    private double hillX;
    private double hillY;
    private double hillZ;

    // Only during an event
    private BossBar bar;
    private int secondsLeft;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, getConfig().getDouble("radius", 5));
        holdSeconds = Math.max(1, getConfig().getInt("hold-seconds", 60));
        maxSeconds = Math.max(1, getConfig().getInt("max-minutes", 10)) * 60;
        minPlayers = getConfig().getInt("min-players", 3);
        for (String line : getConfig().getStringList("rewards")) {
            try {
                rewards.add(parseItem(line));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Reward \"" + line + "\" in the config.yml is wrong: " + e.getMessage());
            }
        }

        hillFile = new File(getDataFolder(), "hill.yml");
        YamlConfiguration hill = read(hillFile);
        hillWorld = hill.getString("world");
        hillX = hill.getDouble("x");
        hillY = hill.getDouble("y");
        hillZ = hill.getDouble("z");

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
        long interval = getConfig().getLong("interval-minutes", 60) * 60 * 20;
        if (interval > 0) {
            getServer().getScheduler().runTaskTimer(this, () -> {
                if (Bukkit.getOnlinePlayers().size() >= minPlayers && getHill() != null && !isRunning()) {
                    start();
                }
            }, interval, interval);
        }
    }

    @Override
    public void onDisable() {
        stop();
    }

    /** Reads an item such as "DIAMOND 8". */
    private static ItemStack parseItem(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || material.isAir() || !material.isItem()) {
            throw new IllegalArgumentException("unknown item " + parts[0]);
        }
        int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
        if (amount < 1 || amount > material.getMaxStackSize()) {
            throw new IllegalArgumentException("the amount must be between 1 and " + material.getMaxStackSize());
        }
        return new ItemStack(material, amount);
    }

    private Location getHill() {
        World world = hillWorld == null ? null : Bukkit.getWorld(hillWorld);
        return world == null ? null : new Location(world, hillX, hillY, hillZ);
    }

    boolean isRunning() {
        return bar != null;
    }

    private void start() {
        heldSeconds.clear();
        secondsLeft = maxSeconds;
        bar = Bukkit.createBossBar(ChatColor.GOLD + "King of the Hill", BarColor.YELLOW, BarStyle.SOLID);
        bar.setProgress(0);
        Bukkit.getOnlinePlayers().forEach(bar::addPlayer);
        Bukkit.broadcastMessage(ChatColor.GOLD + "King of the Hill has started at " + ChatColor.YELLOW + describeHill()
                + ChatColor.GOLD + "! Hold the hill alone for " + holdSeconds + " seconds to win.");
    }

    private void stop() {
        if (bar != null) {
            bar.removeAll();
            bar = null;
        }
    }

    private String describeHill() {
        return "X " + (int) Math.floor(hillX) + ", Y " + (int) Math.floor(hillY) + ", Z " + (int) Math.floor(hillZ)
                + " (" + hillWorld + ")";
    }

    private void tick() {
        if (!isRunning()) {
            return;
        }
        if (--secondsLeft <= 0) {
            stop();
            Bukkit.broadcastMessage(ChatColor.GRAY + "King of the Hill is over. Nobody won.");
            return;
        }

        List<Player> onHill = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isOnHill(player)) {
                onHill.add(player);
            }
        }
        if (onHill.isEmpty()) {
            bar.setTitle(ChatColor.GOLD + "The hill is free!");
            bar.setProgress(0);
        } else if (onHill.size() > 1) {
            bar.setTitle(ChatColor.RED + "The hill is contested!");
        } else {
            hold(onHill.get(0));
        }
    }

    private boolean isOnHill(Player player) {
        Location hill = getHill();
        Location location = player.getLocation();
        if (hill == null || !hill.getWorld().equals(location.getWorld()) || player.isDead()
                || player.getGameMode() == GameMode.SPECTATOR || player.getGameMode() == GameMode.CREATIVE) {
            return false;
        }
        double x = location.getX() - hill.getX();
        double z = location.getZ() - hill.getZ();
        return x * x + z * z <= radius * radius && Math.abs(location.getY() - hill.getY()) <= HEIGHT;
    }

    private void hold(Player king) {
        int held = heldSeconds.merge(king.getUniqueId(), 1, Integer::sum);
        if (held < holdSeconds) {
            bar.setTitle(ChatColor.GOLD + king.getName() + " holds the hill: " + held + "/" + holdSeconds);
            bar.setProgress((double) held / holdSeconds);
            return;
        }
        stop();
        Bukkit.broadcastMessage(ChatColor.GOLD + king.getName() + " is the King of the Hill!");
        for (ItemStack reward : rewards) {
            // Whatever does not fit into the inventory falls on the ground
            for (ItemStack rest : king.getInventory().addItem(reward.clone()).values()) {
                king.getWorld().dropItemNaturally(king.getLocation(), rest);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (isRunning()) {
            bar.addPlayer(event.getPlayer());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + (hillWorld == null ? "There is no hill yet."
                    : "The hill is at " + describeHill() + "." + (isRunning() ? " The event is running!" : "")));
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (!sender.hasPermission("koth.admin")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do that.");
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "sethill" -> setHill(sender);
            case "start" -> {
                if (getHill() == null) {
                    sender.sendMessage(ChatColor.RED + "Stand on the hill and use /koth sethill first.");
                } else if (isRunning()) {
                    sender.sendMessage(ChatColor.RED + "The event is already running.");
                } else {
                    start();
                }
            }
            case "stop" -> {
                if (isRunning()) {
                    stop();
                    Bukkit.broadcastMessage(ChatColor.GRAY + "King of the Hill was stopped.");
                } else {
                    sender.sendMessage(ChatColor.RED + "The event is not running.");
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void setHill(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can set the hill.");
            return;
        }
        Location location = player.getLocation();
        hillWorld = location.getWorld().getName();
        hillX = location.getX();
        hillY = location.getY();
        hillZ = location.getZ();

        YamlConfiguration hill = new YamlConfiguration();
        hill.set("world", hillWorld);
        hill.set("x", hillX);
        hill.set("y", hillY);
        hill.set("z", hillZ);
        try {
            hill.save(hillFile);
            player.sendMessage(ChatColor.GREEN + "The hill is now here.");
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + hillFile, e);
            player.sendMessage(ChatColor.RED + "The hill could not be saved and is lost after a restart.");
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
