package com.leontab.autorestart;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AutoRestartPlugin extends JavaPlugin {

    private static final int COUNTDOWN_SECONDS = 5;
    private static final int MAX_MINUTES = 24 * 60;

    private final List<LocalTime> times = new ArrayList<>();
    private final Set<Long> warnings = new HashSet<>(); // In seconds
    private ZoneId zone;
    private Instant next; // null = no restart is planned
    private boolean byCommand;
    private long lastLeft;
    // The tests replace these two
    Clock clock = Clock.systemUTC();
    Runnable restart;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        times.clear();
        for (String time : getConfig().getStringList("times")) {
            try {
                times.add(LocalTime.parse(time));
            } catch (DateTimeException e) {
                getLogger().warning("The time \"" + time + "\" in the config.yml is wrong. Write it like \"04:00\".");
            }
        }
        zone = ZoneId.systemDefault();
        String name = getConfig().getString("time-zone", "");
        if (!name.isBlank()) {
            try {
                zone = ZoneId.of(name);
            } catch (DateTimeException e) {
                getLogger().warning("There is no time zone " + name + ", using " + zone + ".");
            }
        }
        getConfig().getIntegerList("warnings").stream().filter(minutes -> minutes > 0)
                .forEach(minutes -> warnings.add(minutes * 60L));
        for (long second = 1; second <= COUNTDOWN_SECONDS; second++) {
            warnings.add(second);
        }
        restart = getConfig().getBoolean("use-restart-script", true)
                ? () -> Bukkit.spigot().restart() : Bukkit::shutdown;
        plan(nextAfter(clock.instant()), false);
        getServer().getScheduler().runTaskTimer(this, this::everySecond, 20, 20);
    }

    /** Returns the first restart from the config.yml after this time, or null. */
    Instant nextAfter(Instant start) {
        ZonedDateTime from = start.atZone(zone);
        Instant first = null;
        for (LocalTime time : times) {
            ZonedDateTime restartTime = from.with(time);
            if (!restartTime.isAfter(from)) {
                restartTime = from.plusDays(1).with(time);
            }
            if (first == null || restartTime.toInstant().isBefore(first)) {
                first = restartTime.toInstant();
            }
        }
        return first;
    }

    private void plan(Instant time, boolean manual) {
        next = time;
        byCommand = manual;
        lastLeft = Long.MAX_VALUE;
        if (next != null) {
            // Warnings for times that are already over stay silent
            lastLeft = secondsLeft() + 1;
        }
    }

    private long secondsLeft() {
        return (Duration.between(clock.instant(), next).toMillis() + 999) / 1000;
    }

    void everySecond() {
        if (next == null) {
            return;
        }
        long left = secondsLeft();
        if (left <= 0) {
            Bukkit.broadcastMessage(ChatColor.RED + "The server restarts now.");
            next = null; // Only once, even if stopping takes a while
            restart.run();
            return;
        }
        // A slow server can skip a second, so this does not look for the exact number
        if (warnings.stream().anyMatch(warning -> warning < lastLeft && warning >= left)) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The server restarts in " + describe(left) + ".");
        }
        lastLeft = left;
    }

    private static String describe(long seconds) {
        if (seconds < 60) {
            return seconds + (seconds == 1 ? " second" : " seconds");
        }
        long minutes = (seconds + 59) / 60;
        if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute" : " minutes");
        }
        return minutes / 60 + "h " + minutes % 60 + "m";
    }

    private void show(CommandSender sender) {
        sender.sendMessage(ChatColor.YELLOW + (next == null ? "No restart is planned."
                : "The server restarts in " + describe(Math.max(1, secondsLeft())) + "."));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            show(sender);
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (!sender.hasPermission("autorestart.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            return true;
        }
        if (args[0].equalsIgnoreCase("cancel")) {
            cancel(sender);
            return true;
        }
        int minutes;
        try {
            minutes = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            return false;
        }
        if (minutes < 1 || minutes > MAX_MINUTES) {
            sender.sendMessage(ChatColor.RED + "The minutes must be between 1 and " + MAX_MINUTES + ".");
            return true;
        }
        plan(clock.instant().plusSeconds(minutes * 60L), true);
        everySecond();
        show(sender);
        return true;
    }

    private void cancel(CommandSender sender) {
        if (next == null) {
            sender.sendMessage(ChatColor.RED + "No restart is planned.");
            return;
        }
        Bukkit.broadcastMessage(ChatColor.GREEN + "The next restart was cancelled.");
        // After a restart by command, the ones from the config.yml go on as usual
        plan(nextAfter(byCommand ? clock.instant() : next), false);
        show(sender);
    }
}
