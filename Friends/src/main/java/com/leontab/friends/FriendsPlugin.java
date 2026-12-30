package com.leontab.friends;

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

import java.util.List;
import java.util.UUID;

public class FriendsPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "names.<uuid>" and "added.<uuid>": uuids that this player added

    @Override
    public void onEnable() {
        data = new DataFile(this, "friends.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private List<String> addedBy(String id) {
        return data.yaml.getStringList("added." + id);
    }

    private boolean areFriends(String one, String two) {
        return addedBy(one).contains(two) && addedBy(two).contains(one);
    }

    private void change(String id, String other, boolean add) {
        List<String> added = addedBy(id);
        added.remove(other);
        if (add) {
            added.add(other);
        }
        data.yaml.set("added." + id, added.isEmpty() ? null : added);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have friends.");
            return true;
        }
        String id = player.getUniqueId().toString();
        if (args.length == 0) {
            List<String> friends = addedBy(id).stream().filter(other -> areFriends(id, other)).toList();
            player.sendMessage(ChatColor.GOLD + "Your friends (" + friends.size() + "):");
            for (String friend : friends) {
                boolean isOnline = Bukkit.getPlayer(UUID.fromString(friend)) != null;
                player.sendMessage((isOnline ? ChatColor.GREEN + "● " : ChatColor.GRAY + "○ ")
                        + data.yaml.getString("names." + friend));
            }
            return true;
        }
        if (args.length != 2) {
            return false;
        }
        data.yaml.set("names." + id, player.getName());
        if (args[0].equalsIgnoreCase("remove")) {
            String other = addedBy(id).stream().filter(friend -> args[1].equalsIgnoreCase(
                    data.yaml.getString("names." + friend))).findFirst().orElse(null);
            if (other == null) {
                player.sendMessage(ChatColor.RED + "This player is not on your list.");
                return true;
            }
            change(id, other, false);
            change(other, id, false);
            data.save();
            player.sendMessage(ChatColor.YELLOW + "You are not friends anymore.");
            return true;
        }
        if (!args[0].equalsIgnoreCase("add")) {
            return false;
        }
        Player other = Bukkit.getPlayerExact(args[1]);
        if (other == null || other.equals(player)) {
            player.sendMessage(ChatColor.RED + "This player is not online.");
            return true;
        }
        String otherId = other.getUniqueId().toString();
        if (addedBy(id).contains(otherId)) {
            player.sendMessage(ChatColor.YELLOW + "You already added this player.");
            return true;
        }
        change(id, otherId, true);
        data.yaml.set("names." + otherId, other.getName());
        data.save();
        if (areFriends(id, otherId)) {
            player.sendMessage(ChatColor.GREEN + "You and " + other.getName() + " are friends now!");
            other.sendMessage(ChatColor.GREEN + "You and " + player.getName() + " are friends now!");
        } else {
            player.sendMessage(ChatColor.YELLOW + "You asked " + other.getName() + ".");
            other.sendMessage(ChatColor.YELLOW + player.getName() + " wants to be your friend: /friend add "
                    + player.getName());
        }
        return true;
    }

    private void tellFriends(Player player, String text) {
        String id = player.getUniqueId().toString();
        for (String other : addedBy(id)) {
            Player friend = Bukkit.getPlayer(UUID.fromString(other));
            if (friend != null && areFriends(id, other)) {
                friend.sendMessage(ChatColor.AQUA + "Your friend " + player.getName() + " " + text);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        tellFriends(event.getPlayer(), "is online now.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        tellFriends(event.getPlayer(), "went offline.");
    }
}
