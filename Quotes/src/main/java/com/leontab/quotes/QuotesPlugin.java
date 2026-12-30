package com.leontab.quotes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class QuotesPlugin extends JavaPlugin implements Listener {

    private final Map<String, String> lastMessages = new ConcurrentHashMap<>(); // By name in small letters
    private DataFile data; // "quotes": "name: text"

    @Override
    public void onEnable() {
        data = new DataFile(this, "quotes.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        lastMessages.put(event.getPlayer().getName().toLowerCase(Locale.ROOT),
                event.getPlayer().getName() + ": " + ChatColor.stripColor(event.getMessage()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<String> quotes = data.yaml.getStringList("quotes");
        if (args.length == 2 && args[0].equalsIgnoreCase("save")) {
            String text = lastMessages.get(args[1].toLowerCase(Locale.ROOT));
            if (args[1].equalsIgnoreCase(sender.getName())) {
                sender.sendMessage(ChatColor.RED + "Somebody else has to find you funny.");
            } else if (text == null) {
                sender.sendMessage(ChatColor.RED + "This player did not write anything since the last restart.");
            } else if (quotes.contains(text)) {
                sender.sendMessage(ChatColor.YELLOW + "This quote is already saved.");
            } else {
                quotes.add(text);
                data.yaml.set("quotes", quotes);
                data.save();
                Bukkit.broadcastMessage(ChatColor.AQUA + "Saved forever: " + ChatColor.WHITE + text);
            }
            return true;
        }
        if (args.length > 1) {
            return false;
        }
        List<String> fitting = args.length == 0 ? quotes : quotes.stream()
                .filter(quote -> quote.toLowerCase(Locale.ROOT).startsWith(args[0].toLowerCase(Locale.ROOT) + ": "))
                .toList();
        sender.sendMessage(fitting.isEmpty() ? ChatColor.YELLOW + "There is no quote yet."
                : ChatColor.WHITE + fitting.get(ThreadLocalRandom.current().nextInt(fitting.size())));
        return true;
    }
}
