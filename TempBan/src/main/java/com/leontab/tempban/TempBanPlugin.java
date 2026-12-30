package com.leontab.tempban;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Date;

/** Uses the ban list of the server, so /pardon and /banlist work as usual. */
public class TempBanPlugin extends JavaPlugin {

    private static final long MAX_MILLIS = 365L * 86_400_000;

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            return false;
        }
        long millis = Times.parse(args[1]);
        Player online = Bukkit.getPlayerExact(args[0]);
        OfflinePlayer target = online != null ? online : find(args[0]);
        if (millis == 0 || millis > MAX_MILLIS) {
            sender.sendMessage(ChatColor.RED + "Write the time like 30m, 12h or 7d. One year is the most.");
        } else if (target == null) {
            sender.sendMessage(ChatColor.RED + "A player called " + args[0] + " was never here.");
        } else if (target.isOp() || online != null && online.hasPermission("tempban.exempt")) {
            sender.sendMessage(ChatColor.RED + args[0] + " cannot be banned.");
        } else {
            String reason = args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                    : "You broke the rules.";
            Bukkit.getBanList(BanList.Type.NAME).addBan(target.getName(), reason,
                    new Date(System.currentTimeMillis() + millis), sender.getName());
            if (online != null) {
                online.kickPlayer(ChatColor.RED + "You are banned for " + Times.format(millis) + ".\n" + ChatColor.WHITE
                        + reason);
            }
            sender.sendMessage(ChatColor.GREEN + target.getName() + " is banned for " + Times.format(millis) + ".");
        }
        return true;
    }

    private static OfflinePlayer find(String name) {
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(player.getName())) {
                return player;
            }
        }
        return null;
    }
}
