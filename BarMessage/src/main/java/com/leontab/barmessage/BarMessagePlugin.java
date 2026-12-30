package com.leontab.barmessage;

import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.Locale;

public class BarMessagePlugin extends JavaPlugin implements Listener {

    private BossBar bar;
    private BukkitTask task;
    private int all;
    private int left;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        stop();
    }

    private boolean stop() {
        if (bar == null) {
            return false;
        }
        task.cancel();
        bar.removeAll();
        bar = null;
        return true;
    }

    private BarColor color() {
        try {
            return BarColor.valueOf(getConfig().getString("color", "YELLOW").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            getLogger().warning("The color in the config.yml does not exist.");
            return BarColor.YELLOW;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            sender.sendMessage(stop() ? ChatColor.YELLOW + "The bar is gone." : ChatColor.RED + "There is no bar.");
            return true;
        }
        if (args.length < 2 || !args[0].matches("[1-9][0-9]{0,4}")) {
            return false;
        }
        stop();
        all = Integer.parseInt(args[0]);
        left = all;
        String text = ChatColor.translateAlternateColorCodes('&', String.join(" ", Arrays.copyOfRange(args, 1,
                args.length)));
        bar = getServer().createBossBar(text, color(), BarStyle.SOLID);
        getServer().getOnlinePlayers().forEach(bar::addPlayer);
        task = getServer().getScheduler().runTaskTimer(this, () -> {
            left--;
            if (left <= 0) {
                stop();
            } else {
                bar.setProgress((double) left / all);
            }
        }, 20, 20);
        sender.sendMessage(ChatColor.GREEN + "Everybody sees it for " + all + " seconds.");
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (bar != null) {
            bar.addPlayer(event.getPlayer());
        }
    }

    BossBar bar() {
        return bar;
    }
}
