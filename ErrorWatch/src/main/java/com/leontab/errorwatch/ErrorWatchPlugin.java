package com.leontab.errorwatch;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerPluginException;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class ErrorWatchPlugin extends JavaPlugin implements Listener {

    private static final int MOST = 20;

    private record Problem(int count, LocalTime last) {
    }

    private final Map<String, Problem> problems = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onError(ServerExceptionEvent event) {
        Throwable cause = event.getException().getCause() != null ? event.getException().getCause()
                : event.getException();
        String plugin = event.getException() instanceof ServerPluginException problem
                ? problem.getResponsiblePlugin().getName() : "Server";
        // Errors can come from other threads
        if (Bukkit.isPrimaryThread()) {
            add(plugin, cause);
        } else if (isEnabled()) {
            getServer().getScheduler().runTask(this, () -> add(plugin, cause));
        }
    }

    void add(String plugin, Throwable cause) {
        String place = cause.getStackTrace().length == 0 ? "" : " in " + cause.getStackTrace()[0].getFileName() + ":"
                + cause.getStackTrace()[0].getLineNumber();
        String text = plugin + ": " + cause.getClass().getSimpleName() + place;
        Problem before = problems.remove(text);
        problems.put(text, new Problem(before == null ? 1 : before.count + 1, LocalTime.now()));
        if (problems.size() > MOST) {
            problems.remove(problems.keySet().iterator().next());
        }
        if (before == null) {
            for (Player player : getServer().getOnlinePlayers()) {
                if (player.hasPermission("errorwatch.use")) {
                    player.sendMessage(ChatColor.RED + "New error. " + text);
                }
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("clear")) {
            problems.clear();
            sender.sendMessage(ChatColor.YELLOW + "The list is empty now.");
        } else if (args.length > 0) {
            return false;
        } else if (problems.isEmpty()) {
            sender.sendMessage(ChatColor.GREEN + "No errors since the last start.");
        } else {
            sender.sendMessage(ChatColor.GOLD + "The last errors, the newest at the end:");
            problems.forEach((text, problem) -> sender.sendMessage(ChatColor.RED + text + ChatColor.GRAY + " ("
                    + problem.count + "x, " + problem.last.format(DateTimeFormatter.ofPattern("HH:mm")) + ")"));
        }
        return true;
    }
}
