package com.leontab.emotes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class EmotesPlugin extends JavaPlugin {

    private static final long COOLDOWN_MILLIS = 3000;

    /** One of the texts can be null. */
    private record Emote(String alone, String together) {
    }

    private final Map<String, Emote> emotes = new TreeMap<>();
    private final Map<UUID, Long> nextEmote = new HashMap<>();
    private double radius;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, getConfig().getDouble("radius", 50));
        ConfigurationSection section = getConfig().getConfigurationSection("emotes");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                emotes.put(name.toLowerCase(), new Emote(section.getString(name + ".alone"),
                        section.getString(name + ".together")));
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use emotes.");
            return true;
        }
        Emote emote = args.length == 0 ? null : emotes.get(args[0].toLowerCase());
        if (emote == null || args.length > 2) {
            player.sendMessage(ChatColor.YELLOW + "Emotes: " + String.join(", ", emotes.keySet()));
            return true;
        }
        Player target = null;
        if (args.length == 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null || !player.canSee(target)) {
                player.sendMessage(ChatColor.RED + args[1] + " is not online.");
                return true;
            }
            if (target.equals(player) || !isNear(player, target)) {
                player.sendMessage(ChatColor.RED + "You need another player close to you.");
                return true;
            }
        }
        String text = target == null ? emote.alone() : emote.together();
        long now = System.currentTimeMillis();
        if (text == null) {
            player.sendMessage(ChatColor.RED + (target == null ? "You need another player for this: /emote " + args[0]
                    + " <player>" : "This works only without another player."));
        } else if (nextEmote.getOrDefault(player.getUniqueId(), 0L) > now) {
            player.sendMessage(ChatColor.RED + "Not so fast.");
        } else {
            nextEmote.put(player.getUniqueId(), now + COOLDOWN_MILLIS);
            show(player, target, text);
        }
        return true;
    }

    private boolean isNear(Player player, Player other) {
        return player.getWorld().equals(other.getWorld())
                && player.getLocation().distanceSquared(other.getLocation()) <= radius * radius;
    }

    private void show(Player player, Player target, String text) {
        String message = ChatColor.translateAlternateColorCodes('&', text).replace("%player%", player.getName());
        if (target != null) {
            message = message.replace("%target%", target.getName());
        }
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (isNear(player, viewer)) {
                viewer.sendMessage(message);
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        // Afterwards the server suggests the names of the players
        return args.length == 1 ? emotes.keySet().stream().filter(name -> name.startsWith(args[0].toLowerCase())).toList()
                : null;
    }
}
