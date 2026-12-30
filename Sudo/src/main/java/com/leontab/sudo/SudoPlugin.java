package com.leontab.sudo;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

public class SudoPlugin extends JavaPlugin {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            return false;
        }
        Player player = getServer().getPlayerExact(args[0]);
        String line = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).replaceFirst("^/", "");
        if (line.isBlank()) {
            return false;
        }
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (player.isOp() || player.hasPermission("sudo.exempt")) {
            // Else somebody with this permission could use the rights of the owner
            sender.sendMessage(ChatColor.RED + "You cannot do this with " + player.getName() + ".");
        } else if (isTalking(line)) {
            sender.sendMessage(ChatColor.RED + "You cannot speak for others.");
        } else {
            getLogger().info(sender.getName() + " runs as " + player.getName() + ": /" + line);
            sender.sendMessage(player.performCommand(line) ? ChatColor.GREEN + player.getName() + " ran /" + line
                    : ChatColor.RED + "This command does not exist.");
        }
        return true;
    }

    static boolean isTalking(String line) {
        String name = line.split(" ")[0].toLowerCase(Locale.ROOT);
        name = name.substring(name.indexOf(':') + 1);
        return Set.of("msg", "tell", "w", "me", "say", "teammsg", "tm", "whisper", "r", "reply",
                "shout").contains(name);
    }
}
