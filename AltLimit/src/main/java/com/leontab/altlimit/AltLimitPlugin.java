package com.leontab.altlimit;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/** Only saves a fingerprint of the address, never the address itself. */
public class AltLimitPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "salt" and "accounts.<fingerprint>" with a list of names
    private int maxAccounts;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxAccounts = Math.max(1, getConfig().getInt("max-accounts", 3));
        data = new DataFile(this, "accounts.yml");
        if (!data.yaml.isString("salt")) {
            data.yaml.set("salt", UUID.randomUUID().toString());
            data.save();
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private String fingerprint(InetAddress address) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(data.yaml.getString("salt").getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest.digest(address.getAddress())).substring(0, 24);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // Every Java has SHA-256
        }
    }

    /** Remembers the account and returns whether it may join. */
    boolean mayJoin(String name, InetAddress address) {
        String path = "accounts." + fingerprint(address);
        List<String> names = data.yaml.getStringList(path);
        if (names.stream().anyMatch(name::equalsIgnoreCase)) {
            return true;
        }
        if (names.size() >= maxAccounts) {
            return false;
        }
        names.add(name);
        data.yaml.set(path, names);
        data.save();
        return true;
    }

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        if (event.getResult() == PlayerLoginEvent.Result.ALLOWED
                && !mayJoin(event.getPlayer().getName(), event.getAddress())) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "Too many accounts use your internet connection.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        ConfigurationSection accounts = data.yaml.getConfigurationSection("accounts");
        Set<String> found = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (accounts != null) {
            for (String key : accounts.getKeys(false)) {
                List<String> names = accounts.getStringList(key);
                if (names.stream().anyMatch(args[0]::equalsIgnoreCase)) {
                    found.addAll(names);
                }
            }
        }
        found.remove(args[0]);
        sender.sendMessage(ChatColor.YELLOW + (found.isEmpty() ? "No other accounts of " + args[0] + " are known."
                : "Same connection as " + args[0] + ": " + String.join(", ", found)));
        return true;
    }
}
