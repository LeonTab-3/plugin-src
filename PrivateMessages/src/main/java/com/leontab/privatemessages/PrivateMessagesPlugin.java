package com.leontab.privatemessages;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class PrivateMessagesPlugin extends JavaPlugin implements Listener {

    private static final int MAX_IGNORED = 100;

    private final Map<UUID, UUID> partners = new HashMap<>(); // Who gets the next /r
    // The chat reads this from another thread. The sets inside are never changed, only replaced.
    private final Map<UUID, Set<UUID>> ignored = new ConcurrentHashMap<>();
    private NamespacedKey ignoredKey;

    @Override
    public void onEnable() {
        ignoredKey = new NamespacedKey(this, "ignored");
        Bukkit.getOnlinePlayers().forEach(this::load);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void load(Player player) {
        String saved = player.getPersistentDataContainer().get(ignoredKey, PersistentDataType.STRING);
        if (saved != null) {
            ignored.put(player.getUniqueId(),
                    Arrays.stream(saved.split(",")).map(UUID::fromString).collect(Collectors.toUnmodifiableSet()));
        }
    }

    boolean ignores(Player player, Player sender) {
        return ignored.getOrDefault(player.getUniqueId(), Set.of()).contains(sender.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can write private messages.");
            return true;
        }
        switch (command.getName()) {
            case "msg" -> {
                if (args.length < 2) {
                    return false;
                }
                Player receiver = Bukkit.getPlayerExact(args[0]);
                if (receiver == null || !player.canSee(receiver)) {
                    player.sendMessage(ChatColor.RED + args[0] + " is not online.");
                } else {
                    write(player, receiver, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
                }
            }
            case "r" -> {
                if (args.length == 0) {
                    return false;
                }
                UUID partner = partners.get(player.getUniqueId());
                Player receiver = partner == null ? null : Bukkit.getPlayer(partner);
                if (receiver == null) {
                    player.sendMessage(ChatColor.RED + "There is nobody to answer.");
                } else {
                    write(player, receiver, String.join(" ", args));
                }
            }
            default -> {
                if (args.length > 1) {
                    return false;
                }
                if (args.length == 0) {
                    listIgnored(player);
                } else {
                    toggleIgnored(player, args[0]);
                }
            }
        }
        return true;
    }

    private void write(Player player, Player receiver, String text) {
        if (receiver.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot write to yourself.");
        } else if (ignores(player, receiver)) {
            player.sendMessage(ChatColor.RED + "You ignore " + receiver.getName() + ". Change it with /ignore "
                    + receiver.getName() + ".");
        } else if (ignores(receiver, player) && !player.hasPermission("privatemessages.bypass")) {
            player.sendMessage(ChatColor.RED + receiver.getName() + " does not want messages from you.");
        } else {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "To " + receiver.getName() + ": " + ChatColor.WHITE + text);
            receiver.sendMessage(ChatColor.LIGHT_PURPLE + "From " + player.getName() + ": " + ChatColor.WHITE + text);
            partners.put(player.getUniqueId(), receiver.getUniqueId());
            partners.put(receiver.getUniqueId(), player.getUniqueId());
        }
    }

    private void listIgnored(Player player) {
        Set<UUID> own = ignored.getOrDefault(player.getUniqueId(), Set.of());
        player.sendMessage(ChatColor.YELLOW + (own.isEmpty() ? "You ignore nobody."
                : "You ignore: " + own.stream().map(PrivateMessagesPlugin::nameOf).sorted()
                        .collect(Collectors.joining(", "))));
    }

    private static String nameOf(UUID id) {
        String name = Bukkit.getOfflinePlayer(id).getName();
        return name == null ? "somebody" : name;
    }

    private void toggleIgnored(Player player, String name) {
        Set<UUID> own = new HashSet<>(ignored.getOrDefault(player.getUniqueId(), Set.of()));
        // Works for players who are offline too
        if (own.removeIf(id -> nameOf(id).equalsIgnoreCase(name))) {
            save(player, own);
            player.sendMessage(ChatColor.GREEN + "You can read " + name + " again.");
            return;
        }
        Player other = Bukkit.getPlayerExact(name);
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + name + " is not online.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot ignore yourself.");
        } else if (other.hasPermission("privatemessages.bypass")) {
            player.sendMessage(ChatColor.RED + "You cannot ignore the team.");
        } else if (own.size() >= MAX_IGNORED) {
            player.sendMessage(ChatColor.RED + "You already ignore " + MAX_IGNORED + " players.");
        } else {
            own.add(other.getUniqueId());
            save(player, own);
            player.sendMessage(ChatColor.YELLOW + "You no longer see messages from " + other.getName() + ".");
        }
    }

    private void save(Player player, Set<UUID> own) {
        ignored.put(player.getUniqueId(), Set.copyOf(own));
        if (own.isEmpty()) {
            player.getPersistentDataContainer().remove(ignoredKey);
        } else {
            player.getPersistentDataContainer().set(ignoredKey, PersistentDataType.STRING,
                    own.stream().map(UUID::toString).collect(Collectors.joining(",")));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!event.getPlayer().hasPermission("privatemessages.bypass")) {
            event.getRecipients().removeIf(reader -> ignores(reader, event.getPlayer()));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        load(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        partners.remove(event.getPlayer().getUniqueId());
        ignored.remove(event.getPlayer().getUniqueId());
    }
}
