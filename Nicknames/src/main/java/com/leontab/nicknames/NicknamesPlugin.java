package com.leontab.nicknames;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class NicknamesPlugin extends JavaPlugin implements Listener {

    private NamespacedKey nickKey;

    @Override
    public void onEnable() {
        nickKey = new NamespacedKey(this, "nick");
        getServer().getPluginManager().registerEvents(this, this);
        Bukkit.getOnlinePlayers().forEach(this::showNick);
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (nickOf(player) != null) {
                player.setDisplayName(player.getName());
            }
        }
    }

    private String nickOf(Player player) {
        return player.getPersistentDataContainer().get(nickKey, PersistentDataType.STRING);
    }

    private void showNick(Player player) {
        String nick = nickOf(player);
        if (nick != null) {
            // A star shows that this is not the real name
            player.setDisplayName("*" + nick + ChatColor.RESET);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        if (command.getName().equals("realname")) {
            showRealName(sender, args[0]);
        } else if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can have a nickname.");
        } else if (!player.hasPermission("nicknames.use")) {
            player.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (args[0].equalsIgnoreCase("off")) {
            player.getPersistentDataContainer().remove(nickKey);
            player.setDisplayName(player.getName());
            player.sendMessage(ChatColor.YELLOW + "You use your real name again.");
        } else {
            setNick(player, args[0]);
        }
        return true;
    }

    private void setNick(Player player, String text) {
        String nick = player.hasPermission("nicknames.color")
                ? ChatColor.translateAlternateColorCodes('&', text) : text;
        String plain = ChatColor.stripColor(nick);
        // Unreadable letters would hide who is talking
        if (!plain.matches("[A-Za-z0-9_]{3,16}") || nick.contains(ChatColor.MAGIC.toString())) {
            player.sendMessage(ChatColor.RED + "Use 3 to 16 letters and numbers. Colors like &6 are fine, &k is not.");
        } else if (isTaken(player, plain)) {
            player.sendMessage(ChatColor.RED + "Somebody else has this name.");
        } else {
            player.getPersistentDataContainer().set(nickKey, PersistentDataType.STRING, nick);
            showNick(player);
            player.sendMessage(ChatColor.GREEN + "Your name in the chat: " + player.getDisplayName());
        }
    }

    /** Nobody should be able to pretend to be somebody else. */
    private boolean isTaken(Player player, String plain) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            String nick = nickOf(other);
            if (!other.equals(player) && (other.getName().equalsIgnoreCase(plain)
                    || nick != null && ChatColor.stripColor(nick).equalsIgnoreCase(plain))) {
                return true;
            }
        }
        for (OfflinePlayer other : Bukkit.getOfflinePlayers()) {
            if (plain.equalsIgnoreCase(other.getName()) && !other.getUniqueId().equals(player.getUniqueId())) {
                return true;
            }
        }
        return false;
    }

    private void showRealName(CommandSender sender, String text) {
        String plain = text.startsWith("*") ? text.substring(1) : text;
        for (Player player : Bukkit.getOnlinePlayers()) {
            String nick = nickOf(player);
            if (nick != null && ChatColor.stripColor(nick).equalsIgnoreCase(plain)
                    && (!(sender instanceof Player viewer) || viewer.canSee(player))) {
                sender.sendMessage(ChatColor.YELLOW + plain + " is " + player.getName() + ".");
                return;
            }
        }
        sender.sendMessage(ChatColor.RED + "Nobody here has the nickname " + plain + ".");
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onJoin(PlayerJoinEvent event) {
        showNick(event.getPlayer());
    }
}
