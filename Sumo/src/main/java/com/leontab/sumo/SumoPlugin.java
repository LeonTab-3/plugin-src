package com.leontab.sumo;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

public class SumoPlugin extends JavaPlugin implements Listener {

    private final List<Player> joined = new ArrayList<>();
    // Who is still in, and where they were before the game
    private final Map<Player, Location> playing = new LinkedHashMap<>();
    private File dataFile;
    private int radius;
    private int smallestRadius;
    private int shrinkTicks;
    private ItemStack reward;
    private Arena arena; // The arena of the running game, otherwise null
    private int currentRadius;
    private BukkitTask task; // Makes the arena smaller

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(3, Math.min(30, getConfig().getInt("radius", 6)));
        smallestRadius = Math.max(1, Math.min(radius, getConfig().getInt("smallest-radius", 2)));
        shrinkTicks = Math.max(1, getConfig().getInt("shrink-seconds", 20)) * 20;
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        dataFile = new File(getDataFolder(), "arena.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        endGame();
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
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 5.");
        return new ItemStack(Material.DIAMOND, 5);
    }

    boolean isPlaying(Player player) {
        return playing.containsKey(player);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (args.length == 0) {
            joinOrLeave(player);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (args.length != 1 || !action.matches("arena|start|stop")) {
            return false;
        }
        if (!player.hasPermission("sumo.manage")) {
            player.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            return true;
        }
        switch (action) {
            case "arena" -> setArena(player);
            case "start" -> start(player);
            default -> {
                if (arena == null) {
                    player.sendMessage(ChatColor.RED + "There is no game.");
                } else {
                    broadcast(ChatColor.YELLOW + "The game was stopped.");
                    endGame();
                }
            }
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (arena != null) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.AQUA + player.getName() + " joined Sumo (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /sumo!");
        }
    }

    private void setArena(Player player) {
        if (arena != null) {
            player.sendMessage(ChatColor.RED + "Wait until the game is over.");
            return;
        }
        // The floor will be under the feet of the player
        Location middle = player.getLocation().subtract(0, 1, 0);
        if (!new Arena(middle, radius).isFree()) {
            player.sendMessage(ChatColor.RED + "There must be only air " + radius + " blocks around you, "
                    + (Arena.DEPTH + 1) + " blocks below you and 3 blocks above. Fly up a bit and try again.");
            return;
        }
        YamlConfiguration data = new YamlConfiguration();
        data.set("world", middle.getWorld().getName());
        data.set("x", middle.getBlockX());
        data.set("y", middle.getBlockY());
        data.set("z", middle.getBlockZ());
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
            player.sendMessage(ChatColor.RED + "The arena could not be saved.");
            return;
        }
        new Arena(middle, radius).build();
        player.sendMessage(ChatColor.GREEN + "The arena is ready. Join with /sumo, then use /sumo start.");
    }

    private Arena loadArena() {
        YamlConfiguration data = read(dataFile);
        World world = Bukkit.getWorld(data.getString("world", ""));
        return world == null ? null
                : new Arena(new Location(world, data.getInt("x"), data.getInt("y"), data.getInt("z")), radius);
    }

    private void start(Player sender) {
        if (arena != null) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
            return;
        }
        // Dead players cannot be teleported
        List<Player> ready = joined.stream().filter(player -> !player.isDead()).toList();
        Arena loaded = loadArena();
        if (loaded == null) {
            sender.sendMessage(ChatColor.RED + "Set the arena first with /sumo arena.");
        } else if (!loaded.isFree()) {
            sender.sendMessage(ChatColor.RED + "Somebody built something in the arena. Remove it first.");
        } else if (ready.size() < 2) {
            sender.sendMessage(ChatColor.RED + "At least 2 players have to join with /sumo.");
        } else {
            loaded.build();
            for (int i = 0; i < ready.size(); i++) {
                Player player = ready.get(i);
                Location before = player.getLocation();
                player.leaveVehicle();
                if (player.teleport(loaded.startOf(i, ready.size()))) {
                    playing.put(player, before);
                }
            }
            joined.clear();
            arena = loaded;
            currentRadius = radius;
            broadcast(ChatColor.AQUA + "Push the others off with your bare hands! The arena gets smaller.");
            task = getServer().getScheduler().runTaskTimer(this, this::shrink, shrinkTicks, shrinkTicks);
            checkWinner();
        }
    }

    private void shrink() {
        if (currentRadius > smallestRadius) {
            currentRadius--;
            arena.removeOutside(currentRadius);
            broadcast(ChatColor.YELLOW + "The arena got smaller!");
        }
    }

    private void broadcast(String message) {
        playing.keySet().forEach(player -> player.sendMessage(message));
    }

    private void remove(Player player, String reason) {
        broadcast(ChatColor.RED + reason);
        sendBack(player, playing.remove(player));
        checkWinner();
    }

    private static void sendBack(Player player, Location location) {
        player.setFallDistance(0);
        player.teleport(location);
    }

    private void checkWinner() {
        if (playing.size() > 1) {
            return;
        }
        Player winner = playing.isEmpty() ? null : playing.keySet().iterator().next();
        endGame();
        if (winner != null) {
            Bukkit.broadcastMessage(ChatColor.AQUA + winner.getName() + " won Sumo!");
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void endGame() {
        Map<Player, Location> left = Map.copyOf(playing);
        playing.clear(); // First, because teleporting may call the events below
        left.forEach(SumoPlugin::sendBack);
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (arena != null) {
            arena.build();
            arena = null;
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (arena != null && (isPlaying(event.getPlayer()) || arena.isFloor(event.getBlock()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (arena != null && (isPlaying(event.getPlayer()) || arena.isFloor(event.getBlock()))) {
            event.setCancelled(true);
        }
    }

    // Nobody gets hurt, but hits between the players still push
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !isPlaying(player)) {
            return;
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player attacker
                && isPlaying(attacker)) {
            if (attacker.getInventory().getItemInMainHand().getType().isAir()) {
                event.setDamage(0);
                return;
            }
            attacker.sendMessage(ChatColor.RED + "Only bare hands are allowed.");
        }
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (arena == null || event.getTo() == null || !isPlaying(player)) {
            return;
        }
        if (arena.isOut(event.getTo())) {
            remove(player, player.getName() + " fell and is out.");
        } else if (player.isFlying()) {
            player.setFlying(false);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        joined.remove(event.getPlayer());
        if (isPlaying(event.getPlayer())) {
            remove(event.getPlayer(), event.getPlayer().getName() + " left and is out.");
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
