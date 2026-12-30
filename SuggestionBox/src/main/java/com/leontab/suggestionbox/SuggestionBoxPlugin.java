package com.leontab.suggestionbox;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SuggestionBoxPlugin extends JavaPlugin {

    private DataFile data; // "next" and "ideas.<number>.name|owner|text|votes"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "ideas.yml");
    }

    private List<String> numbers() {
        ConfigurationSection section = data.yaml.getConfigurationSection("ideas");
        return section == null ? List.of() : List.copyOf(section.getKeys(false));
    }

    private List<String> votesFor(String number) {
        return data.yaml.getStringList("ideas." + number + ".votes");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("suggest")) {
            if (args.length < 2) {
                return false;
            }
            suggest(sender, ChatColor.stripColor(String.join(" ", args)));
        } else if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + (numbers().isEmpty() ? "There are no ideas yet." : "The best ideas:"));
            numbers().stream().sorted(Comparator.comparingInt(number -> -votesFor(number).size())).limit(10)
                    .forEach(number -> sender.sendMessage(ChatColor.YELLOW + "#" + number + " "
                            + ChatColor.GREEN + "+" + votesFor(number).size() + " " + ChatColor.WHITE
                            + data.yaml.getString("ideas." + number + ".text")));
        } else if (args.length != 2 || !List.of("vote", "done").contains(args[0].toLowerCase(Locale.ROOT))) {
            return false;
        } else if (!numbers().contains(args[1])) {
            sender.sendMessage(ChatColor.RED + "There is no idea with this number.");
        } else if (args[0].equalsIgnoreCase("done")) {
            done(sender, args[1]);
        } else {
            vote(sender, args[1]);
        }
        return true;
    }

    private void suggest(CommandSender sender, String text) {
        int limit = Math.max(1, getConfig().getInt("max-ideas", 3));
        long own = numbers().stream().filter(number -> sender.getName().equals(
                data.yaml.getString("ideas." + number + ".name"))).count();
        if (own >= limit) {
            sender.sendMessage(ChatColor.RED + "You already have " + limit + " open ideas.");
            return;
        }
        int number = data.yaml.getInt("next", 1);
        data.yaml.set("next", number + 1);
        data.yaml.set("ideas." + number + ".name", sender.getName());
        data.yaml.set("ideas." + number + ".text", text);
        data.save();
        sender.sendMessage(ChatColor.GREEN + "Thank you! Your idea has the number " + number + ".");
    }

    /** The second vote takes the first one back. */
    private void vote(CommandSender sender, String number) {
        List<String> votes = votesFor(number);
        String id = sender instanceof Player player ? player.getUniqueId().toString() : "console";
        boolean isNew = !votes.remove(id);
        if (isNew) {
            votes.add(id);
        }
        data.yaml.set("ideas." + number + ".votes", votes);
        data.save();
        sender.sendMessage(isNew ? ChatColor.GREEN + "You voted for idea " + number + "."
                : ChatColor.YELLOW + "You took your vote back.");
    }

    private void done(CommandSender sender, String number) {
        if (!sender.hasPermission("suggestionbox.manage")) {
            sender.sendMessage(ChatColor.RED + "Only the team can do this.");
            return;
        }
        Bukkit.broadcastMessage(ChatColor.GREEN + "Done! An idea of " + data.yaml.getString("ideas." + number + ".name")
                + ": " + ChatColor.WHITE + data.yaml.getString("ideas." + number + ".text"));
        data.yaml.set("ideas." + number, null);
        data.save();
    }
}
