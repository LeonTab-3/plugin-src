package com.leontab.deathswap;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Whoever dies is out. The world is not changed or reset, so play it far away from your houses. */
public class DeathSwapPlugin extends JavaPlugin implements Listener {

    private static final int MIN_PLAYERS = 2;
    private static final int WARNING_SECONDS = 5;

    private final List<Player> joined = new ArrayList<>();
    private final List<Player> playing = new ArrayList<>();
    private int swapSeconds;
    private ItemStack reward;
    private int secondsLeft;
    private BukkitTask task; // null = no game

    @Override
    public void onEnable() {
        saveDefaultConfig();
        swapSeconds = Math.max(10, getConfig().getInt("swap-seconds", 300));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        getServer().getPluginManager().registerEvents(this, this);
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

    boolean isRunning() {
        return task != null;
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
        if (!sender.hasPermission("deathswap.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == isRunning()) {
            sender.sendMessage(ChatColor.RED + (start ? "The game is already running." : "There is no game."));
        } else if (!start) {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            endGame();
        } else if (joined.size() < MIN_PLAYERS) {
            sender.sendMessage(ChatColor.RED + "At least " + MIN_PLAYERS + " players have to join with /deathswap.");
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
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + player.getName() + " joined Death Swap (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /deathswap!");
        }
    }

    private void start() {
        playing.addAll(joined);
        joined.clear();
        // Every player goes to the next one in this list
        Collections.shuffle(playing);
        secondsLeft = swapSeconds;
        broadcast(ChatColor.LIGHT_PURPLE + "Death Swap begins! Every " + swapSeconds
                + " seconds you swap places. Build traps, the last one alive wins!");
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    private void countDown() {
        secondsLeft--;
        if (secondsLeft > 0 && secondsLeft <= WARNING_SECONDS) {
            broadcast(ChatColor.YELLOW + "Swapping in " + secondsLeft + "...");
        } else if (secondsLeft == 0) {
            secondsLeft = swapSeconds;
            swap();
        }
    }

    private void swap() {
        // First all places, because the players move one after the other
        List<Location> places = playing.stream().map(Player::getLocation).toList();
        for (int i = 0; i < playing.size(); i++) {
            Player player = playing.get(i);
            player.leaveVehicle();
            player.setFallDistance(0);
            player.teleport(places.get((i + 1) % places.size()));
        }
        broadcast(ChatColor.LIGHT_PURPLE + "Swapped!");
    }

    private void endGame() {
        joined.clear();
        playing.clear();
        if (isRunning()) {
            task.cancel();
            task = null;
        }
    }

    private void broadcast(String message) {
        playing.forEach(player -> player.sendMessage(message));
    }

    private void remove(Player player, String reason) {
        broadcast(ChatColor.RED + player.getName() + reason);
        playing.remove(player);
        if (playing.size() == 1) {
            Player winner = playing.get(0);
            endGame();
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + winner.getName() + " won Death Swap!");
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (isRunning() && playing.contains(event.getEntity())) {
            remove(event.getEntity(), " died and is out.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        joined.remove(event.getPlayer());
        if (isRunning() && playing.contains(event.getPlayer())) {
            remove(event.getPlayer(), " left and is out.");
        }
    }
}
