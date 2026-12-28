package com.leontab.happyhour;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class HappyHourPlugin extends JavaPlugin implements Listener {

    private final List<LocalTime> times = new ArrayList<>();
    private Duration duration;
    private double factor;
    private LocalDateTime startedByCommand;
    private boolean active; // As of the last check
    // The tests set this to other times
    Clock clock = Clock.systemDefaultZone();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String text : getConfig().getStringList("times")) {
            try {
                times.add(LocalTime.parse(text));
            } catch (DateTimeParseException e) {
                getLogger().warning("The time \"" + text + "\" in the config.yml is wrong. Write it like \"08:30\".");
            }
        }
        duration = Duration.ofMinutes(Math.max(1, Math.min(1440, getConfig().getInt("duration-minutes", 60))));
        factor = Math.max(1, getConfig().getDouble("experience", 2));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::check, 20, 20);
    }

    boolean isHappyHour() {
        LocalDateTime now = LocalDateTime.now(clock);
        if (startedByCommand != null && contains(startedByCommand, now)) {
            return true;
        }
        for (LocalTime time : times) {
            // A happy hour that began yesterday can go on after midnight
            if (contains(now.toLocalDate().atTime(time), now)
                    || contains(now.toLocalDate().minusDays(1).atTime(time), now)) {
                return true;
            }
        }
        return false;
    }

    private boolean contains(LocalDateTime start, LocalDateTime now) {
        return !now.isBefore(start) && now.isBefore(start.plus(duration));
    }

    private void check() {
        boolean now = isHappyHour();
        if (now != active) {
            active = now;
            Bukkit.broadcastMessage(now ? ChatColor.GOLD + "Happy hour! You get " + factor + "x experience for "
                    + duration.toMinutes() + " minutes!" : ChatColor.YELLOW + "The happy hour is over.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + (isHappyHour() ? "It is happy hour right now!"
                    : times.isEmpty() ? "No happy hour is planned." : "Happy hour starts every day at "
                    + String.join(", ", times.stream().map(LocalTime::toString).toList()) + "."));
            return true;
        }
        if (args.length != 1 || !args[0].equalsIgnoreCase("start")) {
            return false;
        }
        if (!sender.hasPermission("happyhour.start")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (isHappyHour()) {
            sender.sendMessage(ChatColor.RED + "It already is happy hour.");
        } else {
            startedByCommand = LocalDateTime.now(clock);
            check();
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onExperience(PlayerExpChangeEvent event) {
        if (event.getAmount() > 0 && isHappyHour()) {
            event.setAmount((int) Math.round(event.getAmount() * factor));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (isHappyHour()) {
            event.getPlayer().sendMessage(ChatColor.GOLD + "It is happy hour! You get " + factor + "x experience.");
        }
    }
}
