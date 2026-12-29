package com.leontab.musicalchairs;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class MusicalChairsPlugin extends JavaPlugin implements Listener {

    private static final int SECONDS_TO_SIT = 15;
    private static final double REACH = 4;
    private static final float[] MELODY = {0.7f, 0.9f, 1.05f, 1.4f, 1.05f, 0.9f, 1.2f, 0.9f};

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private final Set<Player> playing = new LinkedHashSet<>();
    private final Map<Block, Player> taken = new HashMap<>(); // Who has which chair in this round
    private int shortestMusic;
    private int longestMusic;
    private ItemStack reward;
    private Circle circle; // null = no game
    private boolean music;
    private int note;
    private BukkitTask musicTask;
    private BukkitTask nextTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        shortestMusic = Math.max(1, getConfig().getInt("shortest-music", 5));
        longestMusic = Math.max(shortestMusic, getConfig().getInt("longest-music", 14));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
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
        return playing.contains(player);
    }

    boolean isMusicOn() {
        return music;
    }

    List<Block> chairs() {
        return circle == null ? List.of() : circle.chairs();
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
        boolean start = args[0].equalsIgnoreCase("start");
        if (args.length != 1 || !start && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        if (!player.hasPermission("musicalchairs.manage")) {
            player.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == (circle != null)) {
            player.sendMessage(ChatColor.RED + (start ? "The game is already running." : "There is no game."));
        } else if (start) {
            start(player);
        } else {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            endGame();
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (circle != null) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.AQUA + player.getName() + " joined Musical Chairs (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /musicalchairs!");
        }
    }

    private void start(Player starter) {
        Circle wanted = new Circle(starter.getLocation().getBlock());
        List<Player> ready = joined.stream().filter(player -> !player.isDead() && wanted.isNear(player.getLocation()))
                .toList();
        if (ready.size() < 2) {
            starter.sendMessage(ChatColor.RED
                    + "At least 2 players have to join with /musicalchairs and stand near you.");
            return;
        }
        if (!wanted.isFree(ready.size() - 1)) {
            starter.sendMessage(ChatColor.RED + "The ground has to be flat and empty "
                    + Circle.radiusFor(ready.size() - 1) + " blocks around you.");
            return;
        }
        for (Player player : joined) {
            if (!ready.contains(player)) {
                player.sendMessage(ChatColor.RED + "The game starts without you, because you are too far away.");
            }
        }
        joined.clear();
        playing.addAll(ready);
        circle = wanted;
        broadcast(ChatColor.AQUA + "Run around while the music plays. When it stops, right-click a chair!");
        startRound();
    }

    private void startRound() {
        taken.clear();
        circle.build(playing.size() - 1);
        music = true;
        musicTask = getServer().getScheduler().runTaskTimer(this, this::playNote, 0, 5);
        int seconds = shortestMusic + random.nextInt(longestMusic - shortestMusic + 1);
        nextTask = getServer().getScheduler().runTaskLater(this, this::stopMusic, seconds * 20L);
    }

    private void playNote() {
        float pitch = MELODY[note++ % MELODY.length];
        playing.forEach(player -> player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HARP, 1, pitch));
    }

    private void stopMusic() {
        music = false;
        musicTask.cancel();
        for (Player player : playing) {
            player.sendTitle(ChatColor.RED + "Sit down!", "", 0, 30, 10);
        }
        nextTask = getServer().getScheduler().runTaskLater(this, this::endRound, SECONDS_TO_SIT * 20L);
    }

    /** Everybody without a chair is out. */
    private void endRound() {
        nextTask.cancel();
        if (taken.isEmpty()) {
            broadcast(ChatColor.YELLOW + "Nobody found a chair. Once again!");
            startRound();
            return;
        }
        for (Player player : List.copyOf(playing)) {
            if (!taken.containsValue(player)) {
                broadcast(ChatColor.RED + player.getName() + " has no chair and is out.");
                playing.remove(player);
            }
        }
        if (!finishIfOneIsLeft()) {
            startRound();
        }
    }

    private boolean finishIfOneIsLeft() {
        if (playing.size() > 1) {
            return false;
        }
        Player winner = playing.isEmpty() ? null : playing.iterator().next();
        endGame();
        if (winner != null) {
            Bukkit.broadcastMessage(ChatColor.AQUA + winner.getName() + " won Musical Chairs!");
            for (ItemStack rest : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
        return true;
    }

    private void broadcast(String message) {
        playing.forEach(player -> player.sendMessage(message));
    }

    private void endGame() {
        if (circle == null) {
            return;
        }
        musicTask.cancel();
        nextTask.cancel();
        circle.clear();
        circle = null;
        music = false;
        playing.clear();
        taken.clear();
    }

    private void leave(Player player) {
        broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
        playing.remove(player);
        taken.values().remove(player);
        if (!finishIfOneIsLeft()) {
            endRoundIfFull();
        }
    }

    private void endRoundIfFull() {
        if (!music && taken.size() >= Math.min(circle.chairs().size(), playing.size())) {
            endRound();
        }
    }

    // LOW, so that plugins for sitting on stairs leave the chairs alone
    @EventHandler(priority = EventPriority.LOW)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (circle == null || block == null || !circle.isChair(block)) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !isPlaying(player) || taken.containsValue(player)) {
            return;
        }
        if (music) {
            player.sendMessage(ChatColor.RED + "Wait until the music stops!");
        } else if (taken.containsKey(block)) {
            player.sendMessage(ChatColor.RED + "This chair is taken. Find another one!");
        } else if (player.getLocation().distance(block.getLocation()) > REACH) {
            player.sendMessage(ChatColor.RED + "Go closer to the chair.");
        } else {
            taken.put(block, player);
            broadcast(ChatColor.GREEN + player.getName() + " has a chair.");
            endRoundIfFull();
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (circle != null && circle.isChair(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> circle != null && circle.isChair(block));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (isPlaying(event.getEntity())) {
            leave(event.getEntity());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        joined.remove(event.getPlayer());
        if (isPlaying(event.getPlayer())) {
            leave(event.getPlayer());
        }
    }
}
