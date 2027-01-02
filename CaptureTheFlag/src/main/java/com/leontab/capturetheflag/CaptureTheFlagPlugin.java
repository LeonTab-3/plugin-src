package com.leontab.capturetheflag;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/** Touching the other flag takes it, and touching your own flag with it scores. */
public class CaptureTheFlagPlugin extends JavaPlugin implements Listener {

    private final Team red = new Team("Red", ChatColor.RED, Material.RED_BANNER);
    private final Team blue = new Team("Blue", ChatColor.BLUE, Material.BLUE_BANNER);
    private final List<Player> joined = new ArrayList<>();
    // Where the players were before the round. Who is dead at the end goes back after respawning.
    private final Map<UUID, Location> back = new HashMap<>();
    private int capturesToWin;
    private ItemStack reward;
    private boolean running;
    private NamespacedKey glowKey; // On players who glow because of a flag

    @Override
    public void onEnable() {
        saveDefaultConfig();
        glowKey = new NamespacedKey(this, "glow");
        capturesToWin = Math.max(1, getConfig().getInt("captures-to-win", 3));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
        // The worlds of other plugins are only loaded after all plugins have started
        getServer().getScheduler().runTask(this, () -> {
            reloadConfig(); // A place in a world that was not there yet is missing
            for (Team team : List.of(red, blue)) {
                team.flag = getConfig().getLocation("flags." + team.name);
            }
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
        return running;
    }

    Team getRed() {
        return red;
    }

    Team getBlue() {
        return blue;
    }

    private Team teamOf(Player player) {
        return red.players.contains(player) ? red : blue.players.contains(player) ? blue : null;
    }

    private Team other(Team team) {
        return team == red ? blue : red;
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
        boolean setFlag = action.equals("setflag") && args.length == 2
                && (args[1].equalsIgnoreCase("red") || args[1].equalsIgnoreCase("blue"));
        if (!setFlag && (args.length != 1 || !action.equals("start") && !action.equals("stop"))) {
            return false;
        }
        if (!sender.hasPermission("ctf.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (action.equals("stop")) {
            if (running) {
                broadcast(ChatColor.YELLOW + "The game was stopped.");
                endGame();
            } else {
                sender.sendMessage(ChatColor.RED + "There is no game.");
            }
        } else if (running) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (setFlag) {
            setFlag(sender, args[1].equalsIgnoreCase("red") ? red : blue);
        } else if (!red.isReady() || !blue.isReady()) {
            sender.sendMessage(ChatColor.RED + "Set both flags first with /ctf setflag <red|blue>.");
        } else if (joined.size() < 2) {
            sender.sendMessage(ChatColor.RED + "At least 2 players have to join with /ctf.");
        } else {
            start();
        }
        return true;
    }

    private void setFlag(CommandSender sender, Team team) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can set a flag, because it needs a place.");
            return;
        }
        Block block = player.getLocation().getBlock();
        if (!block.getType().isAir() || !block.getRelative(0, -1, 0).getType().isSolid()) {
            player.sendMessage(ChatColor.RED + "Stand on a solid block. There has to be room for the flag.");
            return;
        }
        if (team.isReady() && team.flag.getBlock().getType() == team.banner) {
            team.hideFlag();
        }
        team.flag = block.getLocation();
        team.showFlag();
        getConfig().set("flags." + team.name, team.flag);
        saveConfig();
        player.sendMessage(ChatColor.GREEN + "The flag of team " + team.name + " stands here now.");
    }

    private void joinOrLeave(Player player) {
        if (running) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined Capture the Flag (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /ctf!");
        }
    }

    private void start() {
        Collections.shuffle(joined);
        for (int i = 0; i < joined.size(); i++) {
            (i % 2 == 0 ? red : blue).players.add(joined.get(i));
        }
        joined.clear();
        running = true;
        for (Team team : List.of(red, blue)) {
            team.captures = 0;
            team.showFlag();
            for (Player player : team.players) {
                back.put(player.getUniqueId(), player.getLocation());
                player.teleport(home(team));
                player.sendMessage(ChatColor.YELLOW + "You are in team " + team
                        + ". Touch the other flag and bring it to yours! " + capturesToWin + " times win.");
            }
        }
    }

    private static Location home(Team team) {
        return team.flag.clone().add(0.5, 0, 0.5);
    }

    private void broadcast(String message) {
        red.players.forEach(player -> player.sendMessage(message));
        blue.players.forEach(player -> player.sendMessage(message));
    }

    private void endGame() {
        joined.clear();
        if (!running) {
            return;
        }
        running = false;
        for (Team team : List.of(red, blue)) {
            returnFlag(team);
            for (Player player : team.players) {
                if (!player.isDead()) {
                    player.teleport(back.remove(player.getUniqueId()));
                }
            }
            team.players.clear();
        }
    }

    private void win(Team team) {
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Team " + team + " won Capture the Flag!");
        List<Player> winners = List.copyOf(team.players);
        endGame();
        for (Player winner : winners) {
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void returnFlag(Team team) {
        if (team.thief != null) {
            stopGlowing(team.thief);
            team.thief = null;
            team.showFlag();
        }
    }

    private void stopGlowing(Player player) {
        if (player.getPersistentDataContainer().has(glowKey, PersistentDataType.BYTE)) {
            player.getPersistentDataContainer().remove(glowKey);
            player.setGlowing(false);
        }
    }

    // Only after a crash, because the glowing is saved with the player
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        stopGlowing(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Team own = running && event.getTo() != null && !player.isDead() ? teamOf(player) : null;
        if (own == null) {
            return;
        }
        Team enemy = other(own);
        if (enemy.thief == null && enemy.isAtFlag(event.getTo())) {
            enemy.thief = player;
            enemy.hideFlag();
            player.getPersistentDataContainer().set(glowKey, PersistentDataType.BYTE, (byte) 1);
            player.setGlowing(true); // Everybody sees who has it
            broadcast(ChatColor.YELLOW + player.getName() + " took the flag of team " + enemy + "!");
        } else if (player.equals(enemy.thief) && own.isAtFlag(event.getTo()) && own.thief == null) {
            // Without the own flag at home it does not count
            returnFlag(enemy);
            own.captures++;
            broadcast(ChatColor.YELLOW + player.getName() + " scored for team " + own + "! Red " + red.captures
                    + " : " + blue.captures + " Blue");
            if (own.captures >= capturesToWin) {
                win(own);
            }
        }
    }

    // Nobody can hurt their own team
    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (running && attacker instanceof Player player && event.getEntity() instanceof Player victim
                && !player.equals(victim) && teamOf(player) != null && teamOf(player) == teamOf(victim)) {
            event.setCancelled(true);
        }
    }

    private void dropFlag(Player player) {
        for (Team team : List.of(red, blue)) {
            if (player.equals(team.thief)) {
                returnFlag(team);
                broadcast(ChatColor.YELLOW + "The flag of team " + team + " is back.");
            }
        }
    }

    // It is only a game, so nobody loses their items
    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (running && teamOf(event.getEntity()) != null) {
            event.setKeepInventory(true);
            event.getDrops().clear();
            event.setKeepLevel(true);
            event.setDroppedExp(0);
            dropFlag(event.getEntity());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        Team team = running ? teamOf(event.getPlayer()) : null;
        if (team != null) {
            event.setRespawnLocation(home(team));
            return;
        }
        Location location = back.remove(event.getPlayer().getUniqueId());
        if (location != null) {
            event.setRespawnLocation(location);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        Team team = running ? teamOf(player) : null;
        if (team == null) {
            return;
        }
        broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
        dropFlag(player);
        team.players.remove(player);
        if (!player.isDead()) {
            player.teleport(back.remove(player.getUniqueId()));
        }
        if (team.players.isEmpty()) {
            win(other(team));
        }
    }

    // The flags and the blocks they stand on
    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Location place = event.getBlock().getLocation();
        for (Team team : List.of(red, blue)) {
            if (team.isReady() && (place.equals(team.flag) || place.equals(team.flag.clone().subtract(0, 1, 0)))
                    && (running || !event.getPlayer().hasPermission("ctf.manage"))) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(ChatColor.RED + "The flag belongs here.");
            }
        }
    }
}
