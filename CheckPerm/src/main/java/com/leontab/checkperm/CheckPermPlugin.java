package com.leontab.checkperm;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class CheckPermPlugin extends JavaPlugin {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 2) {
            return false;
        }
        Player player = getServer().getPlayerExact(args[0]);
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        String name = args[1].toLowerCase(Locale.ROOT);
        boolean has = player.hasPermission(name);
        sender.sendMessage((has ? ChatColor.GREEN + player.getName() + " has " : ChatColor.RED + player.getName()
                + " does not have ") + name + ".");
        sender.sendMessage(ChatColor.GRAY + reason(player, name));
        return true;
    }

    private String reason(Player player, String name) {
        for (PermissionAttachmentInfo info : player.getEffectivePermissions()) {
            if (info.getPermission().equalsIgnoreCase(name) && info.getAttachment() != null) {
                return "The plugin " + info.getAttachment().getPlugin().getName() + " set it to " + info.getValue()
                        + ".";
            }
        }
        Permission permission = getServer().getPluginManager().getPermission(name);
        if (permission == null) {
            return "No plugin knows this permission. Then only operators have it.";
        }
        String who = switch (permission.getDefault()) {
            case TRUE -> "Everybody has it";
            case FALSE -> "Nobody has it";
            case OP -> "Only operators have it";
            case NOT_OP -> "Everybody but operators has it";
        };
        return who + ", if nothing else is set." + (permission.getDescription().isBlank() ? "" : " It means: "
                + permission.getDescription());
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 2) {
            return null; // The names of the players
        }
        String begin = args[1].toLowerCase(Locale.ROOT);
        return getServer().getPluginManager().getPermissions().stream().map(Permission::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(begin)).sorted().limit(50).toList();
    }
}
