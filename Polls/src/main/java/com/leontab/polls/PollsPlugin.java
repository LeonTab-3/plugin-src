package com.leontab.polls;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class PollsPlugin extends JavaPlugin {

    private static final int MAX_ANSWERS = 9;

    private final Map<UUID, Integer> votes = new HashMap<>();
    private String question; // null = no poll
    private List<String> answers = List.of();
    private BukkitTask end;
    private int minutes;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minutes = Math.max(1, getConfig().getInt("minutes", 5));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            show(sender);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("create") || action.equals("end") && args.length == 1) {
            if (!sender.hasPermission("polls.manage")) {
                sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            } else if (action.equals("create")) {
                return create(sender, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
            } else if (question == null) {
                sender.sendMessage(ChatColor.RED + "There is no poll.");
            } else {
                finish();
            }
            return true;
        }
        if (args.length != 1 || !action.matches("[0-9]")) {
            return false;
        }
        if (sender instanceof Player player) {
            vote(player, Integer.parseInt(action));
        } else {
            sender.sendMessage("Only players can vote.");
        }
        return true;
    }

    /** The question and the answers have a slash between them. */
    private boolean create(CommandSender sender, String text) {
        List<String> parts = Arrays.stream(text.split("/")).map(String::trim).filter(part -> !part.isEmpty()).toList();
        if (parts.size() < 3 || parts.size() > MAX_ANSWERS + 1) {
            sender.sendMessage(ChatColor.RED + "Write the question and 2 to " + MAX_ANSWERS
                    + " answers with a / between them.");
            return false;
        }
        if (question != null) {
            sender.sendMessage(ChatColor.RED + "There already is a poll. End it with /poll end.");
            return true;
        }
        question = parts.get(0);
        answers = parts.subList(1, parts.size());
        end = getServer().getScheduler().runTaskLater(this, this::finish, minutes * 60 * 20L);
        Bukkit.broadcastMessage(ChatColor.GOLD + "Poll: " + ChatColor.WHITE + question);
        for (int i = 0; i < answers.size(); i++) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "/poll " + (i + 1) + ChatColor.WHITE + " " + answers.get(i));
        }
        return true;
    }

    private void vote(Player player, int number) {
        if (question == null) {
            player.sendMessage(ChatColor.RED + "There is no poll.");
        } else if (number < 1 || number > answers.size()) {
            player.sendMessage(ChatColor.RED + "Choose a number between 1 and " + answers.size() + ".");
        } else {
            votes.put(player.getUniqueId(), number - 1); // Changing your mind is fine
            player.sendMessage(ChatColor.GREEN + "You voted for: " + answers.get(number - 1));
        }
    }

    private void show(CommandSender sender) {
        if (question == null) {
            sender.sendMessage(ChatColor.YELLOW + "There is no poll right now.");
            return;
        }
        results().forEach(sender::sendMessage);
    }

    private List<String> results() {
        List<String> lines = new ArrayList<>();
        lines.add(ChatColor.GOLD + "Poll: " + ChatColor.WHITE + question);
        for (int i = 0; i < answers.size(); i++) {
            int answer = i;
            long count = votes.values().stream().filter(vote -> vote == answer).count();
            long percent = votes.isEmpty() ? 0 : Math.round(100.0 * count / votes.size());
            lines.add(ChatColor.YELLOW + "" + (i + 1) + ". " + ChatColor.WHITE + answers.get(i) + ChatColor.GRAY + ": "
                    + count + (count == 1 ? " vote" : " votes") + " (" + percent + "%)");
        }
        return lines;
    }

    private void finish() {
        Bukkit.broadcastMessage(ChatColor.GOLD + "The poll is over!");
        results().forEach(Bukkit::broadcastMessage);
        end.cancel();
        question = null;
        votes.clear();
    }
}
