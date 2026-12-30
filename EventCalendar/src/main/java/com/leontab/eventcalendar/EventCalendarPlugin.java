package com.leontab.eventcalendar;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class EventCalendarPlugin extends JavaPlugin {

    static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private DataFile data;
    private long lastMinute;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "events.yml");
        lastMinute = minute(LocalDateTime.now());
        getServer().getScheduler().runTaskTimer(this, () -> pass(LocalDateTime.now()), 100, 100);
    }

    private static long minute(LocalDateTime time) {
        return ChronoUnit.MINUTES.between(LocalDateTime.of(2000, 1, 1, 0, 0), time);
    }

    /** Checks every minute since the last time, so a slow server forgets nothing. */
    void pass(LocalDateTime now) {
        long last = lastMinute;
        lastMinute = minute(now);
        List<String> events = data.yaml.getStringList("events");
        for (String event : events) {
            long start = minute(LocalDateTime.parse(event.substring(0, 16), FORMAT));
            String name = event.substring(17);
            for (int before : getConfig().getIntegerList("reminders")) {
                if (before > 0 && start - before > last && start - before <= lastMinute) {
                    Bukkit.broadcastMessage(ChatColor.GOLD + name + ChatColor.YELLOW + " starts in " + before
                            + (before == 1 ? " minute." : " minutes."));
                }
            }
            if (start > last && start <= lastMinute) {
                Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + name + " starts now!");
            }
        }
        if (events.removeIf(event -> minute(LocalDateTime.parse(event.substring(0, 16), FORMAT)) <= lastMinute)) {
            data.yaml.set("events", events);
            data.save();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<String> events = data.yaml.getStringList("events");
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + (events.isEmpty() ? "No events are planned." : "The next events:"));
            for (int i = 0; i < events.size(); i++) {
                sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + events.get(i));
            }
            return true;
        }
        if (!sender.hasPermission("eventcalendar.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (args[0].equalsIgnoreCase("add") && args.length >= 4) {
            add(sender, events, args);
        } else if (args[0].equalsIgnoreCase("remove") && args.length == 2 && args[1].matches("[1-9][0-9]{0,3}")
                && Integer.parseInt(args[1]) <= events.size()) {
            sender.sendMessage(ChatColor.YELLOW + "Removed: " + events.remove(Integer.parseInt(args[1]) - 1));
            data.yaml.set("events", events);
            data.save();
        } else {
            return false;
        }
        return true;
    }

    private void add(CommandSender sender, List<String> events, String[] args) {
        LocalDateTime start;
        try {
            start = LocalDateTime.parse(args[1] + " " + args[2], FORMAT);
        } catch (DateTimeParseException e) {
            sender.sendMessage(ChatColor.RED + "Write the time like 24.12.2027 18:30.");
            return;
        }
        if (minute(start) <= minute(LocalDateTime.now())) {
            sender.sendMessage(ChatColor.RED + "This time is already over.");
            return;
        }
        events.add(start.format(FORMAT) + " " + String.join(" ", Arrays.copyOfRange(args, 3, args.length)));
        events.sort(Comparator.comparing(event -> LocalDateTime.parse(event.substring(0, 16), FORMAT)));
        data.yaml.set("events", events);
        data.save();
        sender.sendMessage(ChatColor.GREEN + "The event is in the calendar.");
    }
}
