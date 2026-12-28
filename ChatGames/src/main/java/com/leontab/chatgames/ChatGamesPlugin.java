package com.leontab.chatgames;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

public class ChatGamesPlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();
    private final List<ItemStack> rewards = new ArrayList<>();
    // The open riddle or null. Atomic, because chat runs outside the main thread and only one player may win.
    private final AtomicReference<Riddle> current = new AtomicReference<>();
    private List<String> words;
    private int answerSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        words = getConfig().getStringList("words");
        answerSeconds = Math.max(5, getConfig().getInt("answer-seconds", 60));
        int minPlayers = getConfig().getInt("min-players", 2);
        for (String line : getConfig().getStringList("rewards")) {
            try {
                rewards.add(parseItem(line));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Reward \"" + line + "\" in the config.yml is wrong: " + e.getMessage());
            }
        }

        getServer().getPluginManager().registerEvents(this, this);
        long interval = Math.max(1, getConfig().getLong("interval-minutes", 10)) * 60 * 20;
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (Bukkit.getOnlinePlayers().size() >= minPlayers) {
                startRandom();
            }
        }, interval, interval);
    }

    /** Reads an item such as "DIAMOND 1". */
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

    private void startRandom() {
        if (words.isEmpty() || random.nextBoolean()) {
            start(Riddle.math(random));
        } else {
            start(Riddle.scrambled(words.get(random.nextInt(words.size())), random));
        }
    }

    void start(Riddle riddle) {
        current.set(riddle);
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "[Riddle] " + ChatColor.WHITE + riddle.question()
                + ChatColor.GRAY + " The fastest answer in the chat wins!");
        getServer().getScheduler().runTaskLater(this, () -> {
            // Does nothing when the riddle was solved or replaced by a newer one
            if (current.compareAndSet(riddle, null)) {
                Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "[Riddle] " + ChatColor.GRAY
                        + "Time is up. The answer was " + riddle.answer() + ".");
            }
        }, answerSeconds * 20L);
    }

    // HIGHEST and ignoreCancelled: a message stopped by a chat cooldown or a mute does not count
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Riddle riddle = current.get();
        if (riddle != null && riddle.isSolvedBy(event.getMessage()) && current.compareAndSet(riddle, null)) {
            // Items may only be given on the main thread
            getServer().getScheduler().runTask(this, () -> reward(event.getPlayer(), riddle));
        }
    }

    private void reward(Player winner, Riddle riddle) {
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "[Riddle] " + ChatColor.GREEN + winner.getName()
                + " was the fastest! The answer was " + riddle.answer() + ".");
        if (rewards.isEmpty()) {
            return;
        }
        // Whatever does not fit into the inventory falls on the ground
        ItemStack reward = rewards.get(random.nextInt(rewards.size())).clone();
        for (ItemStack rest : winner.getInventory().addItem(reward).values()) {
            winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        startRandom();
        return true;
    }
}
