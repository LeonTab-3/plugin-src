package com.leontab.lagmeter;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

public class LagMeterPlugin extends JavaPlugin implements Listener {

    /** Every value stands for one second. */
    private static final int REMEMBERED_SECONDS = 60;

    private final Deque<Double> speeds = new ArrayDeque<>();
    private BossBar bar;
    private long last;

    @Override
    public void onEnable() {
        bar = Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SEGMENTED_20);
        last = System.nanoTime();
        getServer().getScheduler().runTaskTimer(this, () -> {
            long now = System.nanoTime();
            measure((now - last) / 1_000_000_000.0);
            last = now;
        }, 20, 20);
    }

    @Override
    public void onDisable() {
        if (bar != null) {
            bar.removeAll();
        }
    }

    /** A second should pass between two calls. When it takes longer, the server is slow. */
    void measure(double seconds) {
        speeds.addLast(Math.min(20, 20 / Math.max(0.05, seconds)));
        if (speeds.size() > REMEMBERED_SECONDS) {
            speeds.removeFirst();
        }
        double speed = average(5);
        bar.setTitle(ChatColor.WHITE + "Speed: " + format(speed) + " of 20");
        bar.setProgress(speed / 20);
        bar.setColor(speed > 18 ? BarColor.GREEN : speed > 14 ? BarColor.YELLOW : BarColor.RED);
    }

    /** The average of the last seconds. */
    double average(int seconds) {
        return speeds.stream().skip(Math.max(0, speeds.size() - seconds)).mapToDouble(speed -> speed).average()
                .orElse(20);
    }

    private static String format(double speed) {
        return String.format(Locale.ROOT, "%.1f", speed);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("bar")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can see the bar.");
            } else if (bar.getPlayers().contains(player)) {
                bar.removePlayer(player);
                player.sendMessage(ChatColor.YELLOW + "The bar is gone.");
            } else {
                bar.addPlayer(player);
                player.sendMessage(ChatColor.GREEN + "The bar shows the speed of the server.");
            }
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        Runtime runtime = Runtime.getRuntime();
        long used = (runtime.totalMemory() - runtime.freeMemory()) / 1_048_576;
        sender.sendMessage(ChatColor.GOLD + "Speed (20 is perfect): " + ChatColor.WHITE + format(average(5)) + " now, "
                + format(average(REMEMBERED_SECONDS)) + " in the last minute");
        sender.sendMessage(ChatColor.GOLD + "Memory: " + ChatColor.WHITE + used + " of "
                + runtime.maxMemory() / 1_048_576 + " MB");
        for (World world : Bukkit.getWorlds()) {
            sender.sendMessage(ChatColor.GOLD + world.getName() + ": " + ChatColor.WHITE
                    + world.getLoadedChunks().length + " chunks, " + world.getEntities().size() + " entities");
        }
        return true;
    }
}
