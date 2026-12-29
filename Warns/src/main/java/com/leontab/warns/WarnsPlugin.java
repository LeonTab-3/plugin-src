package com.leontab.warns;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class WarnsPlugin extends JavaPlugin implements Listener {

    private File dataFile;
    private YamlConfiguration data; // <uuid>.reasons and <uuid>.banned-until
    private int kickAt;
    private int banAt;
    private long banMillis;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        kickAt = Math.max(1, getConfig().getInt("kick-at", 3));
        banAt = Math.max(1, getConfig().getInt("ban-at", 5));
        banMillis = Math.max(1, getConfig().getLong("ban-hours", 24)) * 60 * 60 * 1000;
        dataFile = new File(getDataFolder(), "warnings.yml");
        data = read(dataFile);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void save() {
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    List<String> warningsOf(UUID player) {
        return data.getStringList(player + ".reasons");
    }

    private static OfflinePlayer findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(player.getName())) {
                return player;
            }
        }
        return null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("warns") && args.length == 0) {
            if (!(sender instanceof Player player)) {
                return false;
            }
            show(sender, player);
            return true;
        }
        if (command.getName().equals("warn") ? args.length < 2 : args.length != 1) {
            return false;
        }
        if (!sender.hasPermission("warns.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            return true;
        }
        OfflinePlayer target = findPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " has never been here.");
            return true;
        }
        switch (command.getName()) {
            case "warn" -> warn(sender, target, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
            case "unwarn" -> unwarn(sender, target);
            default -> show(sender, target);
        }
        return true;
    }

    private void warn(CommandSender sender, OfflinePlayer target, String reason) {
        List<String> warnings = new ArrayList<>(warningsOf(target.getUniqueId()));
        warnings.add(reason + " (" + sender.getName() + ")");
        data.set(target.getUniqueId() + ".reasons", warnings);
        boolean ban = warnings.size() >= banAt;
        if (ban) {
            data.set(target.getUniqueId() + ".banned-until", clock.millis() + banMillis);
        }
        save();
        sender.sendMessage(ChatColor.GREEN + target.getName() + " now has " + count(warnings.size()) + ".");
        Player online = target.getPlayer();
        if (online == null) {
            return;
        }
        if (ban) {
            online.kickPlayer(banMessage(banMillis));
        } else if (warnings.size() >= kickAt) {
            online.kickPlayer(ChatColor.RED + "You were kicked because you have " + count(warnings.size()) + ". Reason: "
                    + reason);
        } else {
            online.sendMessage(ChatColor.RED + "You were warned: " + reason + " (" + count(warnings.size())
                    + " so far)");
        }
    }

    private void unwarn(CommandSender sender, OfflinePlayer target) {
        List<String> warnings = new ArrayList<>(warningsOf(target.getUniqueId()));
        if (warnings.isEmpty()) {
            sender.sendMessage(ChatColor.RED + target.getName() + " has no warnings.");
            return;
        }
        warnings.remove(warnings.size() - 1);
        data.set(target.getUniqueId().toString(), null);
        if (!warnings.isEmpty()) {
            data.set(target.getUniqueId() + ".reasons", warnings);
        }
        save();
        // Taking a warning back also ends the ban, because it came from that warning
        sender.sendMessage(ChatColor.GREEN + target.getName() + " now has " + count(warnings.size())
                + " and is not banned.");
    }

    private void show(CommandSender sender, OfflinePlayer target) {
        List<String> warnings = warningsOf(target.getUniqueId());
        sender.sendMessage(ChatColor.GOLD + target.getName() + " has " + count(warnings.size()) + ".");
        warnings.forEach(warning -> sender.sendMessage(ChatColor.YELLOW + "- " + warning));
    }

    private static String count(int warnings) {
        return warnings == 0 ? "no warnings" : warnings == 1 ? "1 warning" : warnings + " warnings";
    }

    private static String banMessage(long millisLeft) {
        long hours = (millisLeft + 60 * 60 * 1000 - 1) / (60 * 60 * 1000);
        return ChatColor.RED + "You have too many warnings. You can come back in " + hours
                + (hours == 1 ? " hour." : " hours.");
    }

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        long left = data.getLong(event.getPlayer().getUniqueId() + ".banned-until") - clock.millis();
        if (left > 0) {
            event.disallow(PlayerLoginEvent.Result.KICK_BANNED, banMessage(left));
        }
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
