package com.leontab.countdown;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CountdownPlugin extends JavaPlugin implements Listener {

    private static final int MAX_SECONDS = 24 * 60 * 60;
    private static final int LOUD_SECONDS = 5;
    private static final Pattern TIME = Pattern.compile("(?:(\\d{1,2})h)?(?:(\\d{1,4})m)?(?:(\\d{1,5})s)?");

    private BarColor color;
    private String title;
    private int seconds;
    private int left;
    private BossBar bar;
    private BukkitTask task; // null = no countdown

    @Override
    public void onEnable() {
        saveDefaultConfig();
        String name = getConfig().getString("color", "YELLOW");
        try {
            color = BarColor.valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            getLogger().warning("Unknown color " + name + " in the config.yml, using YELLOW.");
            color = BarColor.YELLOW;
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        stop();
    }

    /** Returns the seconds, or 0 if the text is no time between a second and a day. */
    static int parse(String text) {
        Matcher matcher = TIME.matcher(text.toLowerCase(Locale.ROOT));
        if (!matcher.matches()) {
            return 0;
        }
        int seconds = number(matcher.group(1)) * 3600 + number(matcher.group(2)) * 60 + number(matcher.group(3));
        return seconds > MAX_SECONDS ? 0 : seconds;
    }

    private static int number(String digits) {
        return digits == null ? 0 : Integer.parseInt(digits);
    }

    static String format(int seconds) {
        return seconds >= 3600 ? String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
                : String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            if (task == null) {
                sender.sendMessage(ChatColor.RED + "There is no countdown.");
            } else {
                stop();
                Bukkit.broadcastMessage(ChatColor.YELLOW + "The countdown was stopped.");
            }
            return true;
        }
        int time = parse(args[0]);
        if (time == 0) {
            return false;
        }
        if (task != null) {
            sender.sendMessage(ChatColor.RED + "There already is a countdown. Stop it with /countdown stop.");
            return true;
        }
        String text = args.length == 1 ? getConfig().getString("title", "Countdown")
                : String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        start(time, ChatColor.translateAlternateColorCodes('&', text));
        return true;
    }

    private void start(int time, String text) {
        title = text;
        seconds = time;
        left = time;
        bar = Bukkit.createBossBar("", color, BarStyle.SOLID);
        Bukkit.getOnlinePlayers().forEach(bar::addPlayer);
        updateBar();
        Bukkit.broadcastMessage(ChatColor.GOLD + title + ChatColor.GOLD + ": " + format(left));
        task = getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
    }

    private void updateBar() {
        bar.setTitle(title + ChatColor.RESET + " " + format(left));
        bar.setProgress((double) left / seconds);
    }

    private void tick() {
        left--;
        if (left > 0) {
            updateBar();
            if (left <= LOUD_SECONDS) {
                announce(ChatColor.GOLD + "" + left, Sound.BLOCK_NOTE_BLOCK_PLING);
            }
            return;
        }
        String text = title;
        stop();
        announce(text, Sound.ENTITY_PLAYER_LEVELUP);
        Bukkit.broadcastMessage(ChatColor.GOLD + text + ChatColor.GOLD + ": The time is up!");
    }

    private static void announce(String text, Sound sound) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle(text, "", 0, 25, 5);
            player.playSound(player.getLocation(), sound, 1, 1);
        }
    }

    private void stop() {
        if (task != null) {
            task.cancel();
            task = null;
            bar.removeAll();
        }
    }

    boolean isRunning() {
        return task != null;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (task != null) {
            bar.addPlayer(event.getPlayer());
        }
    }
}
