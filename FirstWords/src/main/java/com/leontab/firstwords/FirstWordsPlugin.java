package com.leontab.firstwords;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class FirstWordsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private NamespacedKey keyOf(String kind) {
        return new NamespacedKey(this, kind);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players come and go.");
            return true;
        }
        if (args.length < 2 || !List.of("join", "quit").contains(args[0].toLowerCase(Locale.ROOT))) {
            return false;
        }
        NamespacedKey key = keyOf(args[0].toLowerCase(Locale.ROOT));
        String text = ChatColor.stripColor(String.join(" ", List.of(args).subList(1, args.length)));
        int limit = Math.max(10, getConfig().getInt("max-length", 80));
        if (text.equalsIgnoreCase("reset")) {
            player.getPersistentDataContainer().remove(key);
            player.sendMessage(ChatColor.YELLOW + "You have the normal message again.");
        } else if (!text.contains("{name}")) {
            // Everybody has to see who it is
            player.sendMessage(ChatColor.RED + "The text needs {name} for your name.");
        } else if (text.length() > limit) {
            player.sendMessage(ChatColor.RED + "Use up to " + limit + " letters.");
        } else {
            player.getPersistentDataContainer().set(key, PersistentDataType.STRING, text);
            player.sendMessage(ChatColor.GREEN + "Everybody will see: " + format(player, text));
        }
        return true;
    }

    private static String format(Player player, String text) {
        return ChatColor.YELLOW + text.replace("{name}", player.getName());
    }

    private String messageOf(Player player, String kind) {
        String text = player.getPersistentDataContainer().get(keyOf(kind), PersistentDataType.STRING);
        return text == null ? null : format(player, text);
    }

    // Empty messages stay empty, for example for hidden staff
    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        String text = messageOf(event.getPlayer(), "join");
        if (text != null && event.getJoinMessage() != null && !event.getJoinMessage().isEmpty()) {
            event.setJoinMessage(text);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent event) {
        String text = messageOf(event.getPlayer(), "quit");
        if (text != null && event.getQuitMessage() != null && !event.getQuitMessage().isEmpty()) {
            event.setQuitMessage(text);
        }
    }
}
