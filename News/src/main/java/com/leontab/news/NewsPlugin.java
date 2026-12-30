package com.leontab.news;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class NewsPlugin extends JavaPlugin implements Listener {

    private static final int SHOWN = 5;

    private DataFile data; // "news": texts, "seen.<uuid>": how many this player knows

    @Override
    public void onEnable() {
        data = new DataFile(this, "news.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void show(CommandSender sender, List<String> news) {
        for (String text : news.subList(Math.max(0, news.size() - SHOWN), news.size())) {
            sender.sendMessage(ChatColor.YELLOW + "- " + ChatColor.WHITE + text);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<String> news = data.yaml.getStringList("news");
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + (news.isEmpty() ? "There are no news." : "News:"));
            show(sender, news);
            return true;
        }
        if (args.length < 2 || !args[0].equalsIgnoreCase("add")) {
            return false;
        }
        if (!sender.hasPermission("news.write")) {
            sender.sendMessage(ChatColor.RED + "Only the team writes news.");
            return true;
        }
        String text = ChatColor.translateAlternateColorCodes('&',
                String.join(" ", List.of(args).subList(1, args.length)));
        news.add(text);
        data.yaml.set("news", news);
        for (Player player : Bukkit.getOnlinePlayers()) {
            data.yaml.set("seen." + player.getUniqueId(), news.size());
        }
        data.save();
        Bukkit.broadcastMessage(ChatColor.GOLD + "News: " + ChatColor.WHITE + text);
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        List<String> news = data.yaml.getStringList("news");
        String path = "seen." + event.getPlayer().getUniqueId();
        int seen = Math.min(data.yaml.getInt(path), news.size());
        if (seen < news.size()) {
            event.getPlayer().sendMessage(ChatColor.GOLD + "New since your last visit:");
            show(event.getPlayer(), news.subList(seen, news.size()));
            data.yaml.set(path, news.size());
            data.save();
        }
    }
}
