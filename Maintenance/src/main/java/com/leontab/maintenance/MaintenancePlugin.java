package com.leontab.maintenance;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

public class MaintenancePlugin extends JavaPlugin implements Listener {

    private boolean closed;
    private String message;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        closed = getConfig().getBoolean("closed");
        message = color(getConfig().getString("message", "&eThe server is closed."));
        getServer().getPluginManager().registerEvents(this, this);
        if (closed) {
            getLogger().warning("The server is closed. Open it with /maintenance off");
        }
    }

    /** A damaged file is kept under another name, because saving would overwrite all settings in it. */
    @Override
    public void saveConfig() {
        File file = new File(getDataFolder(), "config.yml");
        try {
            if (file.exists()) {
                new YamlConfiguration().load(file);
            }
        } catch (IOException | InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                getLogger().log(Level.SEVERE, "Could not read " + file + ", so nothing was saved.", e);
                return;
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        super.saveConfig();
    }

    private static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean on = args.length > 0 && args[0].equalsIgnoreCase("on");
        if (!on && (args.length != 1 || !args[0].equalsIgnoreCase("off"))) {
            return false;
        }
        if (args.length > 1) {
            String text = String.join(" ", List.of(args).subList(1, args.length));
            message = color(text);
            getConfig().set("message", text);
        } else if (on == closed) {
            sender.sendMessage(ChatColor.RED + "The server already is " + (closed ? "closed." : "open."));
            return true;
        }
        closed = on;
        getConfig().set("closed", closed);
        saveConfig();
        if (closed) {
            for (Player player : List.copyOf(Bukkit.getOnlinePlayers())) {
                // Whoever closes the server should not lock themselves out
                if (!player.hasPermission("maintenance.join") && !player.equals(sender)) {
                    player.kickPlayer(message);
                }
            }
        }
        sender.sendMessage(closed ? ChatColor.YELLOW + "The server is closed. Only the team can join."
                : ChatColor.GREEN + "The server is open again.");
        return true;
    }

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        if (closed && event.getResult() == PlayerLoginEvent.Result.ALLOWED
                && !event.getPlayer().hasPermission("maintenance.join")) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, message);
        }
    }

    @EventHandler
    public void onPing(ServerListPingEvent event) {
        if (closed) {
            event.setMotd(message);
        }
    }
}
