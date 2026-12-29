package com.leontab.blockshuffle;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Whoever does not stand on their block in time is out. */
public class BlockShufflePlugin extends JavaPlugin implements Listener {

    private static final int MIN_PLAYERS = 2;

    private final Random random = new Random();
    private final List<Material> blocks = new ArrayList<>();
    private final List<Player> joined = new ArrayList<>();
    // What everybody still has to find. Whoever is done has null.
    private final Map<Player, Material> playing = new LinkedHashMap<>();
    private int roundSeconds;
    private ItemStack reward;
    private int secondsLeft;
    private BukkitTask task; // null = no game

    @Override
    public void onEnable() {
        saveDefaultConfig();
        roundSeconds = Math.max(10, getConfig().getInt("round-seconds", 300));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        Set<Material> found = new LinkedHashSet<>(); // Without duplicates
        for (String name : getConfig().getStringList("blocks")) {
            Material material = Material.matchMaterial(name);
            if (material == null || !material.isBlock()) {
                getLogger().warning("There is no block called " + name + ", see the config.yml.");
            } else {
                found.add(material);
            }
        }
        if (found.isEmpty()) {
            found.add(Material.GRASS_BLOCK);
        }
        blocks.addAll(found);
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

    Material blockOf(Player player) {
        return playing.get(player);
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
        if (!sender.hasPermission("blockshuffle.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == isRunning()) {
            sender.sendMessage(ChatColor.RED + (start ? "The game is already running." : "There is no game."));
        } else if (!start) {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            endGame();
        } else if (joined.size() < MIN_PLAYERS) {
            sender.sendMessage(ChatColor.RED + "At least " + MIN_PLAYERS + " players have to join with /blockshuffle.");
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
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + player.getName() + " joined Block Shuffle (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /blockshuffle!");
        }
    }

    private void start() {
        joined.forEach(player -> playing.put(player, null));
        joined.clear();
        task = getServer().getScheduler().runTaskTimer(this, this::everySecond, 20, 20);
        startRound();
    }

    private void startRound() {
        secondsLeft = roundSeconds;
        for (Map.Entry<Player, Material> entry : playing.entrySet()) {
            entry.setValue(blocks.get(random.nextInt(blocks.size())));
            entry.getKey().sendMessage(ChatColor.LIGHT_PURPLE + "Stand on this block: " + ChatColor.GOLD
                    + entry.getValue().name().toLowerCase(Locale.ROOT).replace('_', ' ') + ChatColor.LIGHT_PURPLE
                    + ". You have " + roundSeconds + " seconds.");
        }
    }

    private void everySecond() {
        secondsLeft--;
        for (Map.Entry<Player, Material> entry : playing.entrySet()) {
            if (entry.getValue() != null && isStandingOn(entry.getKey(), entry.getValue())) {
                entry.setValue(null);
                broadcast(ChatColor.GREEN + entry.getKey().getName() + " found the block!");
            }
        }
        if (playing.values().stream().allMatch(block -> block == null)) {
            broadcast(ChatColor.YELLOW + "Everyone made it. Next round!");
            startRound();
        } else if (secondsLeft <= 0) {
            endRound();
        } else if (secondsLeft == 60 || secondsLeft == 10) {
            broadcast(ChatColor.YELLOW + "" + secondsLeft + " seconds left!");
        }
    }

    private static boolean isStandingOn(Player player, Material block) {
        // Chests are a bit lower than a full block, so the feet are inside of them
        Block feet = player.getLocation().getBlock();
        return feet.getType() == block || feet.getRelative(0, -1, 0).getType() == block;
    }

    private void endRound() {
        List<Player> late = playing.keySet().stream().filter(player -> playing.get(player) != null).toList();
        if (late.size() == playing.size()) {
            broadcast(ChatColor.YELLOW + "Nobody made it, so everyone stays. Next round!");
            startRound();
            return;
        }
        late.forEach(player -> broadcast(ChatColor.RED + player.getName() + " was too slow and is out."));
        late.forEach(playing::remove);
        if (!checkWinner()) {
            startRound();
        }
    }

    private boolean checkWinner() {
        if (playing.size() != 1) {
            return false;
        }
        Player winner = playing.keySet().iterator().next();
        endGame();
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + winner.getName() + " won Block Shuffle!");
        // Dead players lose what is in their inventory
        for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                : winner.getInventory().addItem(reward.clone()).values()) {
            winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
        }
        return true;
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
        playing.keySet().forEach(player -> player.sendMessage(message));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        if (isRunning() && playing.containsKey(player)) {
            playing.remove(player);
            broadcast(ChatColor.RED + player.getName() + " left and is out.");
            checkWinner();
        }
    }
}
