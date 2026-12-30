package com.leontab.chatrooms;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ChatRoomsPlugin extends JavaPlugin implements Listener {

    private record Room(String name, String password, Set<UUID> members) {
    }

    // The chat runs beside the game, so both may read this at the same time
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    private Room roomOf(Player player) {
        return rooms.values().stream().filter(room -> room.members.contains(player.getUniqueId())).findFirst()
                .orElse(null);
    }

    private static void send(Room room, String text) {
        for (UUID id : room.members) {
            Player member = Bukkit.getPlayer(id);
            if (member != null) {
                member.sendMessage(ChatColor.LIGHT_PURPLE + "[" + room.name + "] " + ChatColor.WHITE + text);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use rooms.");
            return true;
        }
        Room room = roomOf(player);
        if (args.length == 0) {
            player.sendMessage(room == null ? ChatColor.YELLOW + "You are in no room. Join one with /room join <name>."
                    : ChatColor.LIGHT_PURPLE + room.name + ": " + ChatColor.WHITE + room.members.stream()
                    .map(Bukkit::getPlayer).filter(Objects::nonNull).map(Player::getName).sorted()
                    .collect(Collectors.joining(", ")));
        } else if (args[0].equalsIgnoreCase("leave") && args.length == 1) {
            player.sendMessage(room == null ? ChatColor.RED + "You are in no room."
                    : ChatColor.YELLOW + "You left the room " + room.name + ".");
            leave(player);
        } else if (args[0].equalsIgnoreCase("join") && (args.length == 2 || args.length == 3)) {
            join(player, args[1], args.length == 3 ? args[2] : "");
        } else {
            return false;
        }
        return true;
    }

    private void join(Player player, String name, String password) {
        if (!name.matches("[A-Za-z0-9_-]{1,16}")) {
            player.sendMessage(ChatColor.RED + "Use up to 16 letters and digits for the name.");
            return;
        }
        Room room = rooms.get(name.toLowerCase(Locale.ROOT));
        if (room != null && room.members.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "You already are in this room.");
            return;
        }
        if (room != null && !room.password.equals(password)) {
            player.sendMessage(ChatColor.RED + "This password is wrong.");
            return;
        }
        leave(player);
        room = rooms.computeIfAbsent(name.toLowerCase(Locale.ROOT),
                id -> new Room(name, password, ConcurrentHashMap.newKeySet()));
        room.members.add(player.getUniqueId());
        send(room, player.getName() + " joined.");
    }

    private void leave(Player player) {
        Room room = roomOf(player);
        if (room != null) {
            room.members.remove(player.getUniqueId());
            send(room, player.getName() + " left.");
            if (room.members.isEmpty()) {
                rooms.values().remove(room);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Room room = roomOf(event.getPlayer());
        if (room == null) {
            return;
        }
        if (event.getMessage().startsWith("!") && event.getMessage().length() > 1) {
            event.setMessage(event.getMessage().substring(1));
        } else {
            event.setCancelled(true);
            send(room, event.getPlayer().getName() + ": " + event.getMessage());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        leave(event.getPlayer());
    }
}
