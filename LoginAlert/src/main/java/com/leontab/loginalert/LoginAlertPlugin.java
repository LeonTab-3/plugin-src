package com.leontab.loginalert;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/** Only saves a fingerprint of the address, never the address itself. */
public class LoginAlertPlugin extends JavaPlugin implements Listener {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int REMEMBERED = 10;

    private DataFile data; // "salt", "players.<uuid>.known" and ".visits"

    @Override
    public void onEnable() {
        data = new DataFile(this, "logins.yml");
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

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.getAddress() != null) {
            remember(player, player.getAddress().getAddress());
        }
    }

    void remember(Player player, InetAddress address) {
        String path = "players." + player.getUniqueId();
        List<String> known = data.yaml.getStringList(path + ".known");
        String fingerprint = fingerprint(address);
        boolean isNew = !known.contains(fingerprint);
        if (isNew) {
            if (!known.isEmpty()) {
                player.sendMessage(ChatColor.RED + "Your account was never used from this connection before."
                        + " If you did not expect this, change your password.");
            }
            known.add(fingerprint);
            data.yaml.set(path + ".known", newest(known));
        }
        List<String> visits = data.yaml.getStringList(path + ".visits");
        visits.add(LocalDateTime.now().format(TIME) + (isNew ? " (new connection)" : ""));
        data.yaml.set(path + ".visits", newest(visits));
        data.save();
    }

    private static List<String> newest(List<String> all) {
        return List.copyOf(all.subList(Math.max(0, all.size() - REMEMBERED), all.size()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            player.sendMessage(ChatColor.GOLD + "Your last visits:");
            data.yaml.getStringList("players." + player.getUniqueId() + ".visits")
                    .forEach(visit -> player.sendMessage(ChatColor.WHITE + visit));
        } else {
            sender.sendMessage("Only players have visits.");
        }
        return true;
    }
}
