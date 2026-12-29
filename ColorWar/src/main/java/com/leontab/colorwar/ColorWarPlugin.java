package com.leontab.colorwar;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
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
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

public class ColorWarPlugin extends JavaPlugin implements Listener {

    private final List<Player> joined = new ArrayList<>();
    private final Map<Player, Team> teams = new LinkedHashMap<>(); // Everybody who plays
    private final Map<Player, Location> before = new HashMap<>(); // Where they were before the game
    private File dataFile;
    private int radius;
    private int seconds;
    private ItemStack reward;
    private Arena arena; // The arena of the running game, otherwise null
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(4, Math.min(30, getConfig().getInt("radius", 12)));
        seconds = Math.max(10, getConfig().getInt("seconds", 90));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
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
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 3.");
        return new ItemStack(Material.DIAMOND, 3);
    }

    Team teamOf(Player player) {
        return teams.get(player);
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
        if (!player.hasPermission("colorwar.manage")) {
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
            Bukkit.broadcastMessage(ChatColor.AQUA + player.getName() + " joined Color War (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /colorwar!");
        }
    }

    private void setArena(Player player) {
        if (arena != null) {
            player.sendMessage(ChatColor.RED + "Wait until the game is over.");
            return;
        }
        // The floor will be under the feet of the player
        Block middle = player.getLocation().getBlock().getRelative(BlockFace.DOWN);
        Arena wanted = new Arena(middle, radius);
        if (!wanted.isFree()) {
            player.sendMessage(ChatColor.RED + "There must be only air " + radius + " blocks around you, also in the "
                    + "layer under your feet. Fly up a bit and try again.");
            return;
        }
        YamlConfiguration data = new YamlConfiguration();
        data.set("world", middle.getWorld().getName());
        data.set("x", middle.getX());
        data.set("y", middle.getY());
        data.set("z", middle.getZ());
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
            player.sendMessage(ChatColor.RED + "The arena could not be saved.");
            return;
        }
        wanted.clean();
        player.sendMessage(ChatColor.GREEN + "The arena is ready. Join with /colorwar, then use /colorwar start.");
    }

    private Arena loadArena() {
        YamlConfiguration data = read(dataFile);
        World world = Bukkit.getWorld(data.getString("world", ""));
        return world == null ? null
                : new Arena(world.getBlockAt(data.getInt("x"), data.getInt("y"), data.getInt("z")), radius);
    }

    private void start(Player sender) {
        if (arena != null) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
            return;
        }
        // Dead players cannot be teleported
        List<Player> ready = new ArrayList<>(joined.stream().filter(player -> !player.isDead()).toList());
        Arena loaded = loadArena();
        if (loaded == null) {
            sender.sendMessage(ChatColor.RED + "Set the arena first with /colorwar arena.");
        } else if (!loaded.isFree()) {
            sender.sendMessage(ChatColor.RED + "Somebody built something in the arena. Remove it first.");
        } else if (ready.size() < 2) {
            sender.sendMessage(ChatColor.RED + "At least 2 players have to join with /colorwar.");
        } else {
            loaded.clean();
            Collections.shuffle(ready);
            for (Player player : ready) {
                Team team = teams.size() % 2 == 0 ? Team.RED : Team.BLUE;
                Location old = player.getLocation();
                player.leaveVehicle();
                if (player.teleport(loaded.startOf(team))) {
                    teams.put(player, team);
                    before.put(player, old);
                    player.sendMessage(ChatColor.GOLD + "You are in team " + team.color + team.title + ChatColor.GOLD
                            + ". Walk over the floor to paint it!");
                }
            }
            joined.clear();
            arena = loaded;
            secondsLeft = seconds;
            bar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
            teams.keySet().forEach(bar::addPlayer);
            updateBar();
            task = getServer().getScheduler().runTaskTimer(this, () -> countDown(), 20, 20);
            finishIfATeamIsEmpty();
        }
    }

    private void updateBar() {
        bar.setTitle(ChatColor.RED + "" + arena.count(Team.RED) + ChatColor.WHITE + " : " + ChatColor.BLUE
                + arena.count(Team.BLUE) + ChatColor.WHITE + "   " + secondsLeft + "s");
        bar.setProgress((double) secondsLeft / seconds);
    }

    private void countDown() {
        secondsLeft--;
        if (secondsLeft <= 0) {
            finish();
        } else {
            updateBar();
        }
    }

    private void broadcast(String message) {
        teams.keySet().forEach(player -> player.sendMessage(message));
    }

    private void finishIfATeamIsEmpty() {
        if (!teams.containsValue(Team.RED) || !teams.containsValue(Team.BLUE)) {
            finish();
        }
    }

    private void finish() {
        int red = arena.count(Team.RED);
        int blue = arena.count(Team.BLUE);
        Team winner = red == blue ? null : red > blue ? Team.RED : Team.BLUE;
        List<Player> winners = teams.keySet().stream().filter(player -> teams.get(player) == winner).toList();
        endGame();
        Bukkit.broadcastMessage(ChatColor.AQUA + "Color War is over! " + ChatColor.RED + red + ChatColor.WHITE + " : "
                + ChatColor.BLUE + blue + ChatColor.AQUA + (winner == null ? ". Nobody wins."
                : ". Team " + winner.color + winner.title + ChatColor.AQUA + " wins!"));
        for (Player player : winners) {
            // Dead players lose what is in their inventory
            for (ItemStack rest : player.isDead() ? List.of(reward.clone())
                    : player.getInventory().addItem(reward.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    private void endGame() {
        Map<Player, Location> left = Map.copyOf(before);
        teams.clear(); // First, because teleporting may call the events below
        before.clear();
        left.forEach(ColorWarPlugin::sendBack);
        if (task != null) {
            task.cancel();
            task = null;
            bar.removeAll();
        }
        if (arena != null) {
            arena.clean();
            arena = null;
        }
    }

    private static void sendBack(Player player, Location location) {
        player.setFallDistance(0);
        player.teleport(location);
    }

    private void remove(Player player) {
        teams.remove(player);
        before.remove(player);
        bar.removePlayer(player);
        broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
        finishIfATeamIsEmpty();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Team team = teamOf(player);
        if (arena == null || team == null || event.getTo() == null) {
            return;
        }
        if (player.isFlying()) {
            player.setFlying(false);
        }
        if (arena.isOut(event.getTo())) {
            player.setFallDistance(0);
            player.teleport(arena.startOf(team));
        } else {
            arena.paint(event.getTo().getBlock().getRelative(BlockFace.DOWN), team);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || teamOf(player) == null) {
            return;
        }
        // Pushing the other team away is allowed, but it does not hurt
        if (event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player other
                && teamOf(other) != null && teamOf(other) != teamOf(player)) {
            event.setDamage(0);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (arena != null && (teamOf(event.getPlayer()) != null || arena.isFloor(event.getBlock()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (arena != null && (teamOf(event.getPlayer()) != null || arena.isFloor(event.getBlock()))) {
            event.setCancelled(true);
        }
    }

    // Only commands can kill a player here. The game sends the player to the usual place then.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (teamOf(event.getEntity()) != null) {
            remove(event.getEntity());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        if (teamOf(player) != null) {
            sendBack(player, before.get(player));
            remove(player);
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
