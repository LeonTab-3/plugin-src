package com.leontab.claims;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;

public class ClaimsPlugin extends JavaPlugin {

    private ClaimStore claims;
    private int maxChunks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxChunks = Math.max(1, getConfig().getInt("max-chunks", 9));
        claims = new ClaimStore(new File(getDataFolder(), "claims.yml"));
        getServer().getPluginManager().registerEvents(new ProtectionListener(claims), this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can claim land.");
            return true;
        }
        try {
            if (command.getName().equals("unclaim")) {
                unclaim(player);
                return true;
            }
            if (args.length == 0) {
                claim(player);
                return true;
            }
            String action = args[0].toLowerCase(Locale.ROOT);
            if (args.length == 1 && action.equals("info")) {
                showInfo(player);
                return true;
            }
            if (args.length == 2 && action.equals("trust")) {
                trust(player, args[1]);
                return true;
            }
            if (args.length == 2 && action.equals("untrust")) {
                untrust(player, args[1]);
                return true;
            }
            return false;
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save the claims", e);
            player.sendMessage(ChatColor.RED + "This works now, but could not be saved. Please tell an admin.");
            return true;
        }
    }

    private void claim(Player player) throws IOException {
        UUID owner = claims.ownerAt(player.getLocation());
        if (owner != null) {
            showInfo(player);
            return;
        }
        long count = claims.countOf(player.getUniqueId());
        if (count >= maxChunks) {
            player.sendMessage(ChatColor.RED + "You already have " + count + " chunks. Give one up with /unclaim.");
            return;
        }
        claims.claim(player.getLocation(), player.getUniqueId());
        player.sendMessage(ChatColor.GREEN + "This chunk is yours now (" + (count + 1) + " of " + maxChunks + ").");
    }

    private void unclaim(Player player) throws IOException {
        UUID owner = claims.ownerAt(player.getLocation());
        if (owner == null) {
            player.sendMessage(ChatColor.RED + "Nobody owns this chunk.");
        } else if (!owner.equals(player.getUniqueId()) && !player.hasPermission("claims.admin")) {
            player.sendMessage(ChatColor.RED + "This is not your chunk.");
        } else {
            claims.unclaim(player.getLocation());
            player.sendMessage(ChatColor.GREEN + "This chunk is free again.");
        }
    }

    private void showInfo(Player player) {
        UUID owner = claims.ownerAt(player.getLocation());
        if (owner == null) {
            player.sendMessage(ChatColor.YELLOW + "Nobody owns this chunk. Use /claim to protect it.");
        } else if (owner.equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "This chunk is yours.");
        } else {
            player.sendMessage(ChatColor.YELLOW + "This chunk belongs to " + Bukkit.getOfflinePlayer(owner).getName()
                    + (claims.isTrusted(owner, player.getUniqueId()) ? ", who trusts you." : "."));
        }
    }

    private void trust(Player player, String name) throws IOException {
        Player friend = Bukkit.getPlayerExact(name);
        if (friend == null || friend.equals(player)) {
            player.sendMessage(ChatColor.RED + "No other player called " + name + " is online.");
            return;
        }
        claims.trust(player.getUniqueId(), friend.getUniqueId());
        player.sendMessage(ChatColor.GREEN + friend.getName() + " can now build in all of your chunks.");
        friend.sendMessage(ChatColor.GREEN + "You can now build in the chunks of " + player.getName() + ".");
    }

    @SuppressWarnings("deprecation") // Looks the player up by name, because they may be offline
    private void untrust(Player player, String name) throws IOException {
        OfflinePlayer other = Bukkit.getOfflinePlayer(name);
        if (claims.untrust(player.getUniqueId(), other.getUniqueId())) {
            player.sendMessage(ChatColor.GREEN + name + " can no longer build in your chunks.");
        } else {
            player.sendMessage(ChatColor.RED + "You do not trust " + name + " anyway.");
        }
    }
}
