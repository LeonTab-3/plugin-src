package com.leontab.seen;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class SeenPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "<name in small letters>.name", ".first" and ".last"

    @Override
    public void onEnable() {
        data = new DataFile(this, "players.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        if (data != null) {
            Bukkit.getOnlinePlayers().forEach(this::remember);
            data.save();
        }
    }

    private void remember(Player player) {
        String key = player.getName().toLowerCase(Locale.ROOT);
        long now = System.currentTimeMillis();
        if (!data.yaml.contains(key)) {
            // The server may know them longer than this plugin
            data.yaml.set(key + ".first", player.getFirstPlayed() > 0 ? player.getFirstPlayed() : now);
        }
        data.yaml.set(key + ".name", player.getName());
        data.yaml.set(key + ".last", now);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        remember(event.getPlayer());
        data.save();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remember(event.getPlayer());
        data.save();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1 || !args[0].matches("\\w{1,16}")) {
            return false;
        }
        String key = args[0].toLowerCase(Locale.ROOT);
        if (!data.yaml.contains(key)) {
            sender.sendMessage(ChatColor.RED + args[0] + " was never here.");
            return true;
        }
        Player player = Bukkit.getPlayerExact(args[0]);
        long now = System.currentTimeMillis();
        String name = data.yaml.getString(key + ".name");
        // Hidden members of the team stay hidden
        boolean visible = player != null && (!(sender instanceof Player viewer) || viewer.canSee(player));
        sender.sendMessage(ChatColor.YELLOW + name + (visible ? " is online."
                : " was here " + Times.format(now - data.yaml.getLong(key + ".last")) + " ago."));
        sender.sendMessage(ChatColor.GRAY + "First visit: "
                + Times.format(now - data.yaml.getLong(key + ".first")) + " ago");
        return true;
    }
}
