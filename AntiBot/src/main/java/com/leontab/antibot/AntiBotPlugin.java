package com.leontab.antibot;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Deque;

public class AntiBotPlugin extends JavaPlugin implements Listener {

    // The login runs beside the server, so everything here is used by several threads
    private final Deque<Long> joins = new ArrayDeque<>();
    private long closedUntil;
    private int refused;
    private int maxJoins;
    private long windowMillis;
    private long closedMillis;
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxJoins = Math.max(1, getConfig().getInt("joins", 6));
        windowMillis = Math.max(1, getConfig().getLong("seconds", 10)) * 1000;
        closedMillis = Math.max(1, getConfig().getLong("closed-seconds", 120)) * 1000;
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public synchronized boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1 || args.length == 1 && !args[0].equalsIgnoreCase("open")) {
            return false;
        }
        if (args.length == 1) {
            closedUntil = 0;
            joins.clear();
            sender.sendMessage(ChatColor.GREEN + "New players can join.");
            return true;
        }
        long left = closedUntil - clock.millis();
        sender.sendMessage(left > 0
                ? ChatColor.RED + "New players have to wait " + (left + 999) / 1000 + " more seconds. Refused: "
                        + refused
                : ChatColor.GREEN + "Everything is calm. New players can join.");
        return true;
    }

    /** Counts a new account and returns whether it may join. */
    synchronized boolean mayJoin() {
        long now = clock.millis();
        if (closedUntil > now) {
            refused++;
            return false;
        }
        joins.removeIf(time -> time <= now - windowMillis);
        joins.add(now);
        if (joins.size() <= maxJoins) {
            return true;
        }
        joins.clear();
        closedUntil = now + closedMillis;
        refused = 1;
        getLogger().warning("Many new accounts are joining. New players have to wait for now.");
        return false;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() == AsyncPlayerPreLoginEvent.Result.ALLOWED
                && !Bukkit.getOfflinePlayer(event.getUniqueId()).hasPlayedBefore() && !mayJoin()) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    "Too many new players are joining right now. Please try again in some minutes.");
        }
    }
}
