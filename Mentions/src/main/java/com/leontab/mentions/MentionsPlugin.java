package com.leontab.mentions;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MentionsPlugin extends JavaPlugin implements Listener {

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{2,16}");

    private NamespacedKey offKey;

    @Override
    public void onEnable() {
        offKey = new NamespacedKey(this, "off");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can be mentioned.");
            return true;
        }
        if (player.getPersistentDataContainer().has(offKey, PersistentDataType.BYTE)) {
            player.getPersistentDataContainer().remove(offKey);
            player.sendMessage(ChatColor.GREEN + "You hear a sound when somebody writes your name.");
        } else {
            player.getPersistentDataContainer().set(offKey, PersistentDataType.BYTE, (byte) 1);
            player.sendMessage(ChatColor.YELLOW + "You do not hear a sound for your name anymore.");
        }
        return true;
    }

    static boolean mentions(String message, String name) {
        Matcher matcher = NAME.matcher(ChatColor.stripColor(message));
        while (matcher.find()) {
            if (matcher.group().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String message = event.getMessage();
        Player writer = event.getPlayer();
        List<Player> readers = List.copyOf(event.getRecipients());
        // The chat runs beside the server, but sounds and player data belong to the server
        getServer().getScheduler().runTask(this, () -> {
            for (Player reader : readers) {
                if (!reader.equals(writer) && reader.isOnline() && mentions(message, reader.getName())
                        && !reader.getPersistentDataContainer().has(offKey, PersistentDataType.BYTE)) {
                    reader.playSound(reader.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 2);
                }
            }
        });
    }
}
