package com.leontab.secretchat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SecretChatPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, String> words = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Moves every letter forward by the letters of the word. */
    static String encode(String text, String word) {
        StringBuilder result = new StringBuilder();
        int position = 0;
        for (char letter : text.toCharArray()) {
            char first = letter >= 'a' && letter <= 'z' ? 'a' : letter >= 'A' && letter <= 'Z' ? 'A' : 0;
            if (first == 0) {
                result.append(letter);
            } else {
                int step = word.charAt(position++ % word.length()) % 25 + 1;
                result.append((char) (first + (letter - first + step) % 26));
            }
        }
        return result.toString();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have secrets.");
            return true;
        }
        if (command.getName().equals("secretword")) {
            if (args.length > 1) {
                return false;
            }
            if (args.length == 0) {
                words.remove(player.getUniqueId());
                player.sendMessage(ChatColor.YELLOW + "You have no code word any more.");
            } else {
                words.put(player.getUniqueId(), args[0]);
                player.sendMessage(ChatColor.GREEN + "Your code word is set. Write with /secret <text>.");
            }
            return true;
        }
        String word = words.get(player.getUniqueId());
        if (args.length == 0) {
            return false;
        }
        if (word == null) {
            player.sendMessage(ChatColor.RED + "First set a code word with /secretword <word>.");
            return true;
        }
        String text = String.join(" ", args);
        String start = ChatColor.DARK_AQUA + "[Secret] " + player.getName() + ": ";
        for (Player other : getServer().getOnlinePlayers()) {
            boolean knowsIt = word.equals(words.get(other.getUniqueId()));
            other.sendMessage(start + (knowsIt ? ChatColor.WHITE + text : ChatColor.DARK_GRAY + encode(text, word)));
        }
        getLogger().info(player.getName() + " wrote a secret message: " + text);
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        words.remove(event.getPlayer().getUniqueId());
    }
}
