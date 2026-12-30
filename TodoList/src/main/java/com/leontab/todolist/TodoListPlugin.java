package com.leontab.todolist;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class TodoListPlugin extends JavaPlugin {

    private DataFile data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "list.yml");
    }

    /** The keys in their order. The players use the place in this list as the number. */
    private List<String> keys() {
        return List.copyOf(data.yaml.getKeys(false));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            show(sender);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("add") && args.length > 1) {
            add(sender, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
            return true;
        }
        if (args.length != 2 || !List.of("take", "done", "remove").contains(action)) {
            return false;
        }
        List<String> keys = keys();
        int number = args[1].matches("[1-9][0-9]{0,3}") ? Integer.parseInt(args[1]) : 0;
        if (number < 1 || number > keys.size()) {
            sender.sendMessage(ChatColor.RED + "There is no number " + args[1] + " on the list.");
            return true;
        }
        String key = keys.get(number - 1);
        String text = data.yaml.getString(key + ".text");
        String taken = data.yaml.getString(key + ".taken");
        if (action.equals("take")) {
            if (taken != null && !taken.equals(sender.getName())) {
                sender.sendMessage(ChatColor.RED + taken + " already does this.");
                return true;
            }
            // Taking it again gives it back
            data.yaml.set(key + ".taken", taken == null ? sender.getName() : null);
            sender.sendMessage(taken == null ? ChatColor.GREEN + "This is yours now: " + text
                    : ChatColor.YELLOW + "Somebody else can do this now: " + text);
        } else if (action.equals("done")) {
            data.yaml.set(key, null);
            Bukkit.broadcastMessage(ChatColor.GREEN + sender.getName() + " finished: " + text);
        } else if (sender.isOp() || sender.getName().equals(data.yaml.getString(key + ".author"))) {
            data.yaml.set(key, null);
            sender.sendMessage(ChatColor.YELLOW + "Removed: " + text);
        } else {
            sender.sendMessage(ChatColor.RED + "Only the author can remove this.");
        }
        data.save();
        return true;
    }

    private void add(CommandSender sender, String text) {
        if (keys().size() >= Math.max(1, getConfig().getInt("max-entries", 50))) {
            sender.sendMessage(ChatColor.RED + "The list is full. Finish something first.");
            return;
        }
        int next = 1;
        for (String key : keys()) {
            next = Math.max(next, Integer.parseInt(key) + 1);
        }
        data.yaml.set(next + ".text", text);
        data.yaml.set(next + ".author", sender.getName());
        data.save();
        sender.sendMessage(ChatColor.GREEN + "It is on the list.");
    }

    private void show(CommandSender sender) {
        List<String> keys = keys();
        sender.sendMessage(ChatColor.GOLD + (keys.isEmpty() ? "Everything is done!" : "To do:"));
        for (int i = 0; i < keys.size(); i++) {
            String taken = data.yaml.getString(keys.get(i) + ".taken");
            sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + ChatColor.WHITE
                    + data.yaml.getString(keys.get(i) + ".text") + (taken == null ? "" : ChatColor.GRAY + " (" + taken
                    + ")"));
        }
    }
}
