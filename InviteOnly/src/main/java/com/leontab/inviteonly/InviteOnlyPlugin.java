package com.leontab.inviteonly;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

/** Players who were here before never need an invitation. */
public class InviteOnlyPlugin extends JavaPlugin implements Listener {

    private boolean enabled;
    private int maxInvites;
    private DataFile data; // "<name>" with the uuid of who invited them

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enabled = getConfig().getBoolean("enabled");
        maxInvites = Math.max(0, getConfig().getInt("invites", 3));
        data = new DataFile(this, "invited.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        if (command.getName().equals("inviteonly")) {
            boolean on = args[0].equalsIgnoreCase("on");
            if (!on && !args[0].equalsIgnoreCase("off")) {
                return false;
            }
            enabled = on;
            getConfig().set("enabled", on);
            saveConfig();
            sender.sendMessage(ChatColor.GREEN + (on ? "New players need an invitation now." : "Everybody can join."));
            return true;
        }
        String id = sender instanceof Player player ? player.getUniqueId().toString() : "console";
        List<String> own = data.yaml.getKeys(false).stream().filter(name -> id.equals(data.yaml.getString(name)))
                .toList();
        String name = args[0].toLowerCase(Locale.ROOT);
        if (name.equals("list")) {
            sender.sendMessage(ChatColor.YELLOW + "You invited: "
                    + (own.isEmpty() ? "nobody" : String.join(", ", own)));
        } else if (!name.matches("[a-z0-9_]{3,16}")) {
            sender.sendMessage(ChatColor.RED + "This is not a name that players can have.");
        } else if (data.yaml.contains(name)) {
            sender.sendMessage(ChatColor.RED + args[0] + " is already invited.");
        } else if (own.size() >= maxInvites && !sender.hasPermission("inviteonly.manage")) {
            sender.sendMessage(ChatColor.RED + "You can only invite " + maxInvites + " players.");
        } else {
            data.yaml.set(name, id);
            data.save();
            sender.sendMessage(ChatColor.GREEN + args[0] + " can join now.");
        }
        return true;
    }

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        if (enabled && event.getResult() == PlayerLoginEvent.Result.ALLOWED && !player.hasPlayedBefore()
                && !player.isOp() && !data.yaml.contains(player.getName().toLowerCase(Locale.ROOT))) {
            event.disallow(PlayerLoginEvent.Result.KICK_WHITELIST, "You need an invitation from a player.");
        }
    }
}
