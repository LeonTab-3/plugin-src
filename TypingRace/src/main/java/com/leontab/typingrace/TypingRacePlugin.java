package com.leontab.typingrace;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TypingRacePlugin extends JavaPlugin implements Listener {

    private String sentence; // Null while no race runs
    private long startedAt;
    private long nextAt;
    private int race;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<String> sentences = getConfig().getStringList("sentences");
        long now = System.currentTimeMillis();
        if (sentence != null) {
            sender.sendMessage(ChatColor.RED + "A race is already running.");
        } else if (now < nextAt) {
            sender.sendMessage(ChatColor.RED + "Wait " + (nextAt - now + 999) / 1000 + " more seconds.");
        } else if (sentences.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "There are no sentences in the config.yml.");
        } else {
            start(sentences.get(ThreadLocalRandom.current().nextInt(sentences.size())).trim());
        }
        return true;
    }

    void start(String text) {
        sentence = text;
        startedAt = System.currentTimeMillis();
        int number = ++race;
        // An invisible mark after every word finds out who copies the text
        getServer().broadcastMessage(ChatColor.GOLD + "Type this: " + ChatColor.WHITE + text.replace(" ", "\u200b "));
        int seconds = Math.max(10, getConfig().getInt("seconds", 60));
        getServer().getScheduler().runTaskLater(this, () -> {
            if (sentence != null && race == number) {
                stop();
                getServer().broadcastMessage(ChatColor.YELLOW + "Nobody was fast enough.");
            }
        }, seconds * 20L);
    }

    private void stop() {
        sentence = null;
        nextAt = System.currentTimeMillis() + Math.max(0, getConfig().getInt("wait", 60)) * 1000L;
    }

    // The chat runs in another thread, so only the check happens here
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String wanted = sentence;
        String text = event.getMessage().trim();
        Player player = event.getPlayer();
        if (wanted == null) {
            return;
        }
        if (text.replace("\u200b", "").equalsIgnoreCase(wanted)) {
            event.setCancelled(true);
            boolean isCopied = text.contains("\u200b");
            getServer().getScheduler().runTask(this, () -> answer(player, wanted, isCopied));
        }
    }

    private void answer(Player player, String wanted, boolean isCopied) {
        if (isCopied) {
            player.sendMessage(ChatColor.RED + "Copying is not typing.");
        } else if (wanted.equals(sentence)) {
            double seconds = Math.max(0.1, (System.currentTimeMillis() - startedAt) / 1000.0);
            long speed = Math.round(wanted.split(" ").length * 60 / seconds);
            stop();
            getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " wins with " + speed
                    + " words per minute!");
        }
    }
}
