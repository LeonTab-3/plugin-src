package com.leontab.party;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class PartyPlugin extends JavaPlugin implements Listener {

    private static class Group {
        private final Set<UUID> members = new LinkedHashSet<>();
        private final Set<UUID> invited = new HashSet<>();
    }

    private final Map<UUID, Group> groups = new HashMap<>(); // By member

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static void send(Group group, String text) {
        for (UUID id : group.members) {
            Player member = Bukkit.getPlayer(id);
            if (member != null) {
                member.sendMessage(ChatColor.BLUE + "[Party] " + ChatColor.WHITE + text);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can be in a party.");
            return true;
        }
        Group group = groups.get(player.getUniqueId());
        if (command.getName().equals("pc")) {
            if (group == null) {
                player.sendMessage(ChatColor.RED + "You are in no party.");
            } else if (args.length == 0) {
                return false;
            } else {
                send(group, player.getName() + ": " + String.join(" ", args));
            }
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(group == null ? ChatColor.YELLOW + "You are in no party. Use /party invite <player>."
                    : ChatColor.BLUE + "Party: " + ChatColor.WHITE + group.members.stream().map(Bukkit::getPlayer)
                    .filter(Objects::nonNull).map(Player::getName).collect(Collectors.joining(", ")));
            return true;
        }
        if (args[0].equalsIgnoreCase("leave") && args.length == 1) {
            player.sendMessage(ChatColor.YELLOW + (group == null ? "You are in no party." : "You left the party."));
            leave(player);
            return true;
        }
        if (args.length != 2) {
            return false;
        }
        Player other = Bukkit.getPlayerExact(args[1]);
        if (other == null || other.equals(player)) {
            player.sendMessage(ChatColor.RED + "This player is not online.");
        } else if (args[0].equalsIgnoreCase("invite")) {
            invite(player, other);
        } else if (args[0].equalsIgnoreCase("join")) {
            join(player, groups.get(other.getUniqueId()));
        } else {
            return false;
        }
        return true;
    }

    private void invite(Player player, Player other) {
        Group group = groups.computeIfAbsent(player.getUniqueId(), id -> new Group());
        group.members.add(player.getUniqueId());
        if (group.members.contains(other.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "This player already is in your party.");
            return;
        }
        group.invited.add(other.getUniqueId());
        player.sendMessage(ChatColor.GREEN + "You invited " + other.getName() + ".");
        other.sendMessage(ChatColor.GREEN + player.getName() + " invites you: /party join " + player.getName());
    }

    private void join(Player player, Group group) {
        if (group == null || !group.invited.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "This player did not invite you.");
        } else if (group.members.size() >= Math.max(2, getConfig().getInt("max-players", 8))) {
            player.sendMessage(ChatColor.RED + "This party is full.");
        } else {
            leave(player);
            group.invited.remove(player.getUniqueId());
            group.members.add(player.getUniqueId());
            groups.put(player.getUniqueId(), group);
            send(group, player.getName() + " joined.");
        }
    }

    private void leave(Player player) {
        Group group = groups.remove(player.getUniqueId());
        if (group != null) {
            group.members.remove(player.getUniqueId());
            send(group, player.getName() + " left.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        leave(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (event.getEntity() instanceof Player victim && attacker instanceof Player player && !player.equals(victim)
                && groups.containsKey(player.getUniqueId())
                && groups.get(player.getUniqueId()) == groups.get(victim.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
