package com.leontab.mute;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MutePlugin extends JavaPlugin implements Listener {

    // The chat runs beside the server
    private final Map<UUID, Long> mutedUntil = new ConcurrentHashMap<>();
    private final Set<String> blocked = new HashSet<>();
    private volatile boolean chatMuted;
    private DataFile data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().getStringList("blocked-commands").forEach(name -> blocked.add(name.toLowerCase(Locale.ROOT)));
        data = new DataFile(this, "mutes.yml");
        for (String id : data.yaml.getKeys(false)) {
            mutedUntil.put(UUID.fromString(id), data.yaml.getLong(id));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("mutechat")) {
            chatMuted = !chatMuted;
            Bukkit.broadcastMessage(chatMuted ? ChatColor.RED + "Only the team can write now."
                    : ChatColor.GREEN + "Everybody can write again.");
            return true;
        }
        boolean isMute = command.getName().equals("mute");
        if (args.length != (isMute ? 2 : 1)) {
            return false;
        }
        Player player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (!isMute) {
            boolean wasMuted = mutedUntil.remove(player.getUniqueId()) != null;
            save();
            sender.sendMessage(wasMuted ? ChatColor.GREEN + player.getName() + " can write again."
                    : ChatColor.RED + player.getName() + " is not muted.");
        } else if (player.hasPermission("mute.exempt")) {
            sender.sendMessage(ChatColor.RED + player.getName() + " cannot be muted.");
        } else {
            long millis = Times.parse(args[1]);
            if (millis == 0) {
                sender.sendMessage(ChatColor.RED + "Write the time like 30s, 10m or 2h.");
                return true;
            }
            mutedUntil.put(player.getUniqueId(), System.currentTimeMillis() + millis);
            save();
            player.sendMessage(ChatColor.RED + "You cannot write for " + Times.format(millis) + ".");
            sender.sendMessage(ChatColor.GREEN + player.getName() + " is muted for " + Times.format(millis) + ".");
        }
        return true;
    }

    private void save() {
        long now = System.currentTimeMillis();
        mutedUntil.values().removeIf(time -> time <= now);
        data.yaml.getKeys(false).forEach(id -> data.yaml.set(id, null));
        mutedUntil.forEach((id, time) -> data.yaml.set(id.toString(), time));
        data.save();
    }

    /** Tells the player why, and returns true if they cannot write. */
    private boolean isSilent(Player player, boolean isChat) {
        if (player.hasPermission("mute.exempt")) {
            return false;
        }
        long left = mutedUntil.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis();
        if (left > 0) {
            player.sendMessage(ChatColor.RED + "You are muted for " + Times.format(left) + ".");
            return true;
        }
        if (isChat && chatMuted) {
            player.sendMessage(ChatColor.RED + "Only the team can write now.");
            return true;
        }
        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        event.setCancelled(isSilent(event.getPlayer(), true));
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        String name = event.getMessage().substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
        if (blocked.contains(name.substring(name.indexOf(':') + 1))) {
            event.setCancelled(isSilent(event.getPlayer(), false));
        }
    }
}
