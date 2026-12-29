package com.leontab.hideandseek;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The seeker cannot see or walk while the others hide. Then a hit finds a player. */
public class HideAndSeekPlugin extends JavaPlugin implements Listener {

    private static final int MIN_PLAYERS = 2;

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private final List<Player> hiders = new ArrayList<>();
    private Player seeker;
    private int hideSeconds;
    private int seekSeconds;
    private ItemStack reward;
    private boolean hiding; // The time before the search
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task; // null = no game

    @Override
    public void onEnable() {
        saveDefaultConfig();
        hideSeconds = Math.max(5, getConfig().getInt("hide-seconds", 30));
        seekSeconds = Math.max(10, getConfig().getInt("seek-seconds", 300));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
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

    boolean isRunning() {
        return task != null;
    }

    Player getSeeker() {
        return seeker;
    }

    List<Player> getHiders() {
        return hiders;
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
        boolean start = args[0].equalsIgnoreCase("start");
        if (args.length != 1 || !start && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        if (!sender.hasPermission("hideandseek.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == isRunning()) {
            sender.sendMessage(ChatColor.RED + (start ? "The game is already running." : "There is no game."));
        } else if (!start) {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            endGame();
        } else if (joined.size() < MIN_PLAYERS) {
            sender.sendMessage(ChatColor.RED + "At least " + MIN_PLAYERS + " players have to join with /hideandseek.");
        } else {
            start();
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (isRunning()) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined Hide and Seek (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /hideandseek!");
        }
    }

    private void start() {
        hiders.addAll(joined);
        joined.clear();
        seeker = hiders.remove(random.nextInt(hiders.size()));
        hiding = true;
        secondsLeft = hideSeconds;
        bar = Bukkit.createBossBar("", BarColor.BLUE, BarStyle.SOLID);
        bar.addPlayer(seeker);
        hiders.forEach(bar::addPlayer);
        broadcast(ChatColor.AQUA + seeker.getName() + " is the seeker. The others have " + hideSeconds
                + " seconds to hide!");
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
        updateGame();
    }

    private void updateGame() {
        bar.setTitle(hiding ? "Hide! " + secondsLeft + "s"
                : hiders.size() + (hiders.size() == 1 ? " player" : " players") + " hidden, " + secondsLeft + "s");
        bar.setProgress((double) secondsLeft / (hiding ? hideSeconds : seekSeconds));
        if (hiding) {
            // Only a short effect, so it goes away by itself even after a crash
            seeker.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false));
        }
    }

    private void countDown() {
        secondsLeft--;
        if (secondsLeft <= 0 && !hiding) {
            win("The hiders", List.copyOf(hiders));
            return;
        }
        if (secondsLeft <= 0) {
            hiding = false;
            secondsLeft = seekSeconds;
            seeker.removePotionEffect(PotionEffectType.BLINDNESS);
            broadcast(ChatColor.AQUA + "The search begins! " + seeker.getName() + " finds players by hitting them.");
        }
        updateGame();
    }

    private void win(String who, List<Player> winners) {
        Bukkit.broadcastMessage(ChatColor.AQUA + who + " won Hide and Seek!");
        endGame();
        for (Player winner : winners) {
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void endGame() {
        joined.clear();
        hiders.clear();
        if (isRunning()) {
            task.cancel();
            task = null;
            bar.removeAll();
            if (hiding) {
                seeker.removePotionEffect(PotionEffectType.BLINDNESS);
            }
            seeker = null;
        }
    }

    private void broadcast(String message) {
        if (bar != null) {
            bar.getPlayers().forEach(player -> player.sendMessage(message));
        }
    }

    private boolean isPlaying(Player player) {
        return player.equals(seeker) || hiders.contains(player);
    }

    private void found(Player hider) {
        broadcast(ChatColor.YELLOW + hider.getName() + " was found!");
        removeHider(hider);
    }

    private void removeHider(Player hider) {
        hiders.remove(hider);
        bar.removePlayer(hider);
        if (hiders.isEmpty()) {
            win(seeker.getName(), List.of(seeker));
        } else {
            updateGame();
        }
    }

    // Hits between players in the game do no damage
    @EventHandler(priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!isRunning() || !(event.getDamager() instanceof Player attacker)
                || !(event.getEntity() instanceof Player victim) || !isPlaying(attacker) || !isPlaying(victim)) {
            return;
        }
        event.setCancelled(true);
        if (attacker.equals(seeker) && !hiding) {
            found(victim);
        }
    }

    // Looking around and falling is fine, walking is not
    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (isRunning() && hiding && event.getPlayer().equals(seeker) && event.getTo() != null
                && (event.getFrom().getX() != event.getTo().getX() || event.getFrom().getZ() != event.getTo().getZ())) {
            event.setCancelled(true);
        }
    }

    // Respawning somewhere else would be unfair
    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (isRunning() && hiders.contains(event.getEntity())) {
            broadcast(ChatColor.YELLOW + event.getEntity().getName() + " died and is out.");
            removeHider(event.getEntity());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        if (!isRunning() || !isPlaying(player)) {
            return;
        }
        broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
        if (player.equals(seeker)) {
            win("The hiders", List.copyOf(hiders));
        } else {
            removeHider(player);
        }
    }
}
