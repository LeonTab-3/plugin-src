package com.leontab.wouldyourather;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

public class WouldYouRatherPlugin extends JavaPlugin {

    private final Map<UUID, Integer> votes = new HashMap<>();
    private String[] answers; // Null while there is no question

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("wouldyourather")) {
            List<String> questions = getConfig().getStringList("questions").stream()
                    .filter(question -> question.split("\\|").length == 2).toList();
            if (answers != null || questions.isEmpty()) {
                sender.sendMessage(ChatColor.RED + (answers != null ? "First answer the last question."
                        : "There are no questions in the config.yml."));
            } else {
                ask(questions.get(ThreadLocalRandom.current().nextInt(questions.size())));
            }
            return true;
        }
        if (args.length != 1 || !args[0].matches("[12]")) {
            return false;
        }
        if (answers == null) {
            sender.sendMessage(ChatColor.RED + "There is no question.");
        } else if (sender instanceof Player player) {
            votes.put(player.getUniqueId(), Integer.parseInt(args[0]) - 1);
            player.sendMessage(ChatColor.GREEN + "You would rather " + answers[Integer.parseInt(args[0]) - 1] + ".");
        }
        return true;
    }

    void ask(String question) {
        answers = Stream.of(question.split("\\|")).map(String::trim).toArray(String[]::new);
        votes.clear();
        getServer().broadcastMessage(ChatColor.GOLD + "Would you rather " + ChatColor.AQUA + answers[0]
                + ChatColor.GOLD + " (/choose 1) or " + ChatColor.LIGHT_PURPLE + answers[1] + ChatColor.GOLD
                + " (/choose 2)?");
        getServer().getScheduler().runTaskLater(this, this::finish,
                Math.max(5, getConfig().getInt("seconds", 30)) * 20L);
    }

    private void finish() {
        long first = votes.values().stream().filter(vote -> vote == 0).count();
        long percent = votes.isEmpty() ? 0 : Math.round(first * 100.0 / votes.size());
        getServer().broadcastMessage(votes.isEmpty() ? ChatColor.YELLOW + "Nobody could decide."
                : ChatColor.AQUA + answers[0] + ": " + percent + "%" + ChatColor.GOLD + ", " + ChatColor.LIGHT_PURPLE
                        + answers[1] + ": " + (100 - percent) + "%");
        answers = null;
    }
}
