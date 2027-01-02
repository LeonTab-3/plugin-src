package com.leontab.redlight;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;

public class RedLightPlugin extends JavaPlugin implements Listener {

    private static final double FINISH_RADIUS = 2.5;
    /** Nobody can stop in the same moment, so the first ticks of red do not count. */
    private static final int GRACE_TICKS = 15;

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private final List<Player> players = new ArrayList<>();
    private Location start;
    private Location finish;
    private int greenMin;
    private int greenMax;
    private int redTicks;
    private int maxTicks;
    private ItemStack reward;
    private boolean green;
    private int lightTicks; // Until the light changes
    private int redFor; // How long it has been red
    private int totalTicks;
    private BossBar bar;
    private BukkitTask task; // null = no game

    @Override
    public void onEnable() {
        saveDefaultConfig();
        greenMin = Math.max(1, getConfig().getInt("green-min", 2)) * 20;
        greenMax = Math.max(greenMin, getConfig().getInt("green-max", 6) * 20);
        redTicks = Math.max(2, getConfig().getInt("red", 3)) * 20;
        maxTicks = Math.max(30, getConfig().getInt("max-seconds", 300)) * 20;
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
        // The worlds of other plugins are only loaded after all plugins have started
        getServer().getScheduler().runTask(this, () -> {
            reloadConfig(); // A place in a world that was not there yet is missing
            start = getConfig().getLocation("start");
            finish = getConfig().getLocation("finish");
        });
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        endGame();
    }

    /** A damaged file is kept under another name, because saving would overwrite all settings in it. */
    @Override
    public void saveConfig() {
        File file = new File(getDataFolder(), "config.yml");
        try {
            if (file.exists()) {
                new YamlConfiguration().load(file);
            }
        } catch (IOException | InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                getLogger().log(Level.SEVERE, "Could not read " + file + ", so nothing was saved.", e);
                return;
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        super.saveConfig();
    }

    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 3.");
        return new ItemStack(Material.DIAMOND, 3);
    }

    boolean isRunning() {
        return task != null;
    }

    boolean isGreen() {
        return green;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                joinOrLeave(player);
            } else {
                sender.sendMessage("Only players can join.");
            }
            return true;
        }
        String action = args[0].toLowerCase();
        if (args.length != 1 || !List.of("start", "stop", "setstart", "setfinish").contains(action)) {
            return false;
        }
        if (!sender.hasPermission("redlight.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (action.equals("stop")) {
            if (isRunning()) {
                broadcast(ChatColor.YELLOW + "The game was stopped.");
                endGame();
            } else {
                sender.sendMessage(ChatColor.RED + "There is no game.");
            }
        } else if (isRunning()) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (!action.equals("start")) {
            setPlace(sender, action.equals("setstart"));
        } else if (start == null || finish == null || !start.isWorldLoaded() || !finish.isWorldLoaded()) {
            sender.sendMessage(ChatColor.RED + "Use /redlight setstart and /redlight setfinish first.");
        } else if (joined.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Nobody joined with /redlight yet.");
        } else {
            start();
        }
        return true;
    }

    private void setPlace(CommandSender sender, boolean isStart) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can do this, because it needs a place.");
            return;
        }
        if (isStart) {
            start = player.getLocation();
            getConfig().set("start", start);
        } else {
            finish = player.getLocation();
            getConfig().set("finish", finish);
        }
        saveConfig();
        player.sendMessage(ChatColor.GREEN + "The " + (isStart ? "start" : "finish") + " is here now.");
    }

    private void joinOrLeave(Player player) {
        if (isRunning()) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined Red Light, Green Light ("
                    + joined.size() + (joined.size() == 1 ? " player" : " players") + "). Join with /redlight!");
        }
    }

    private void start() {
        players.addAll(joined);
        joined.clear();
        totalTicks = 0;
        bar = Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SOLID);
        for (Player player : players) {
            player.leaveVehicle();
            player.teleport(start);
            bar.addPlayer(player);
        }
        broadcast(ChatColor.YELLOW + "Run to the finish while the light is green. Who moves on red goes back!");
        switchLight(true);
        task = getServer().getScheduler().runTaskTimer(this, this::tick, 1, 1);
    }

    private void switchLight(boolean toGreen) {
        green = toGreen;
        redFor = 0;
        lightTicks = green ? greenMin + random.nextInt(greenMax - greenMin + 1) : redTicks;
        bar.setColor(green ? BarColor.GREEN : BarColor.RED);
        bar.setTitle(green ? ChatColor.GREEN + "GREEN - Run!" : ChatColor.RED + "RED - Stop!");
        for (Player player : players) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, green ? 2 : 0.5f);
        }
    }

    private void tick() {
        totalTicks++;
        if (totalTicks >= maxTicks) {
            broadcast(ChatColor.YELLOW + "The time is over. Nobody won.");
            endGame();
            return;
        }
        redFor++;
        lightTicks--;
        if (lightTicks <= 0) {
            switchLight(!green);
        }
    }

    private void endGame() {
        joined.clear();
        players.clear();
        if (isRunning()) {
            task.cancel();
            task = null;
            bar.removeAll();
        }
    }

    private void broadcast(String message) {
        players.forEach(player -> player.sendMessage(message));
    }

    private void remove(Player player) {
        joined.remove(player);
        if (players.remove(player)) {
            bar.removePlayer(player);
            if (players.isEmpty()) {
                endGame();
            }
        }
    }

    // Riding is no moving for the server, so nobody would notice it on red
    @EventHandler(ignoreCancelled = true)
    public void onEnterVehicle(VehicleEnterEvent event) {
        if (event.getEntered() instanceof Player player && players.contains(player)) {
            event.setCancelled(true);
        }
    }

    // Falling and looking around are fine
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (!isRunning() || to == null || !players.contains(player)
                || event.getFrom().getX() == to.getX() && event.getFrom().getZ() == to.getZ()) {
            return;
        }
        if (!green && redFor > GRACE_TICKS) {
            // Who already stands at the start cannot go back any further
            if (!start.getWorld().equals(to.getWorld()) || start.distanceSquared(to) > 4) {
                player.sendMessage(ChatColor.RED + "You moved! Back to the start.");
            }
            event.setTo(start.clone());
        } else if (finish.getWorld().equals(to.getWorld())
                && finish.distanceSquared(to) <= FINISH_RADIUS * FINISH_RADIUS) {
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " won Red Light, Green Light!");
            endGame();
            for (ItemStack rest : player.getInventory().addItem(reward.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        remove(event.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remove(event.getPlayer());
    }
}
