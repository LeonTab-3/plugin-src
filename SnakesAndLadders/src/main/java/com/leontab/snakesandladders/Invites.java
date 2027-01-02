package com.leontab.snakesandladders;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

/** Lets two players start a game: "/game <player>" asks, "/game accept" says yes. */
class Invites {

    private static final long VALID_MILLIS = 60_000;

    private record Invite(UUID from, long time) {
    }

    private final Map<UUID, Invite> invites = new HashMap<>(); // The invited player
    private final String command;
    private final String game;
    private final BiConsumer<Player, Player> start;

    Invites(String command, String game, BiConsumer<Player, Player> start) {
        this.command = command;
        this.game = game;
        this.start = start;
    }

    boolean run(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can play.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("accept")) {
            Invite invite = invites.remove(player.getUniqueId());
            Player other = invite == null || System.currentTimeMillis() - invite.time() > VALID_MILLIS ? null
                    : Bukkit.getPlayer(invite.from());
            if (other == null) {
                player.sendMessage(ChatColor.RED + "Nobody is waiting for you.");
            } else {
                start.accept(other, player);
            }
            return true;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.RED + "You need somebody else to play with.");
        } else {
            invites.put(other.getUniqueId(), new Invite(player.getUniqueId(), System.currentTimeMillis()));
            player.sendMessage(ChatColor.YELLOW + "You asked " + other.getName() + ".");
            other.sendMessage(ChatColor.GOLD + player.getName() + " wants to play " + game + " with you. Join with /"
                    + command + " accept.");
        }
        return true;
    }
}
