package com.leontab.helpop;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class HelpOpPlugin extends JavaPlugin implements Listener {

    private static final int MAX_OPEN = 50;

    private final Map<String, String> open = new LinkedHashMap<>();
    private final Map<UUID, Long> waiting = new HashMap<>();
    private final Map<String, String> answers = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("answer")) {
            return args.length >= 2
                    && answer(sender, args[0], String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
        }
        if (args.length == 0) {
            if (!sender.hasPermission("helpop.answer")) {
                return false;
            }
            sender.sendMessage(ChatColor.GOLD + (open.isEmpty() ? "There are no open questions." : "Open questions:"));
            open.forEach((name, text) -> sender.sendMessage(ChatColor.YELLOW + name + ": " + ChatColor.WHITE + text));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can ask.");
            return true;
        }
        long left = waiting.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis();
        if (left > 0) {
            player.sendMessage(ChatColor.RED + "You can ask again in " + (left + 999) / 1000 + " seconds.");
            return true;
        }
        if (open.size() >= MAX_OPEN && !open.containsKey(player.getName())) {
            open.remove(open.keySet().iterator().next());
        }
        waiting.put(player.getUniqueId(),
                System.currentTimeMillis() + Math.max(0, getConfig().getLong("wait-seconds", 30)) * 1000);
        String text = String.join(" ", args);
        open.put(player.getName(), text);
        int members = tellTeam(ChatColor.GOLD + "[Question] " + ChatColor.YELLOW + player.getName() + ": "
                + ChatColor.WHITE + text);
        player.sendMessage(ChatColor.GREEN + (members == 0 ? "Nobody of the team is here. They will see it later."
                : "The team has your question."));
        return true;
    }

    private int tellTeam(String text) {
        int members = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("helpop.answer")) {
                player.sendMessage(text);
                members++;
            }
        }
        return members;
    }

    private boolean answer(CommandSender sender, String name, String text) {
        String asked = open.keySet().stream().filter(name::equalsIgnoreCase).findFirst().orElse(null);
        if (asked == null) {
            sender.sendMessage(ChatColor.RED + name + " has no open question.");
            return true;
        }
        open.remove(asked);
        String message = ChatColor.GOLD + "[Answer] " + ChatColor.YELLOW + sender.getName() + ": " + ChatColor.WHITE
                + text;
        Player player = Bukkit.getPlayerExact(asked);
        if (player == null) {
            answers.put(asked, message);
        } else {
            player.sendMessage(message);
        }
        tellTeam(ChatColor.GRAY + sender.getName() + " answered " + asked + ": " + text);
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String answer = answers.remove(player.getName());
        if (answer != null) {
            player.sendMessage(answer);
        }
        if (!open.isEmpty() && player.hasPermission("helpop.answer")) {
            player.sendMessage(ChatColor.GOLD + "Open questions: " + open.size() + ". See them with /helpop.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        long until = waiting.getOrDefault(event.getPlayer().getUniqueId(), 0L);
        if (until < System.currentTimeMillis()) {
            waiting.remove(event.getPlayer().getUniqueId());
        }
    }
}
