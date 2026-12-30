package com.leontab.wordchain;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class WordChainPlugin extends JavaPlugin implements Listener {

    private final Set<String> words = new HashSet<>();
    private volatile String last; // Null while no game runs
    private Player lastPlayer;
    private long until;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (last != null && System.currentTimeMillis() > until) {
                stop();
            }
        }, 20, 20);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1 || !args[0].equalsIgnoreCase("start") && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        boolean isStart = args[0].equalsIgnoreCase("start");
        if (isStart == (last != null)) {
            sender.sendMessage(ChatColor.RED + (isStart ? "A game is already running." : "No game is running."));
        } else if (isStart) {
            start("minecraft");
        } else {
            stop();
        }
        return true;
    }

    void start(String word) {
        words.clear();
        words.add(word);
        last = word;
        lastPlayer = null;
        until = System.currentTimeMillis() + 60_000;
        getServer().broadcastMessage(ChatColor.GOLD + "Word chain! The first word is " + ChatColor.WHITE + word
                + ChatColor.GOLD + ". The next one begins with " + letter() + ".");
    }

    private void stop() {
        last = null;
        getServer().broadcastMessage(ChatColor.GOLD + "The chain is over. It had " + words.size() + " words.");
    }

    private String letter() {
        return last.substring(last.length() - 1).toUpperCase(Locale.ROOT);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String text = event.getMessage().trim();
        if (last != null && text.matches("\\p{L}{2,20}")) {
            Player player = event.getPlayer();
            getServer().getScheduler().runTask(this, () -> play(player, text.toLowerCase(Locale.ROOT)));
        }
    }

    void play(Player player, String word) {
        if (last == null || !word.startsWith(last.substring(last.length() - 1))) {
            return;
        }
        if (player.equals(lastPlayer)) {
            player.sendMessage(ChatColor.RED + "Let somebody else play.");
        } else if (!words.add(word)) {
            player.sendMessage(ChatColor.RED + "This word was already there.");
        } else {
            last = word;
            lastPlayer = player;
            until = System.currentTimeMillis() + 30_000;
            getServer().broadcastMessage(ChatColor.GREEN + word + ChatColor.GRAY + " (" + words.size()
                    + ") The next one begins with " + letter() + ".");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (event.getPlayer().equals(lastPlayer)) {
            lastPlayer = null;
        }
    }
}
