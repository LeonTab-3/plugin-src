package com.leontab.serverlinks;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ServerLinksPlugin extends JavaPlugin implements Listener {

    private final Map<String, String> links = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("links");
        for (String name : section == null ? Set.<String>of() : section.getKeys(false)) {
            String address = section.getString(name, "");
            if (isLink(address)) {
                links.put(name, address);
            } else {
                getLogger().warning("The link \"" + name + "\" has to begin with https:// or http://.");
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean isLink(String text) {
        return text.matches("https?://[^\\s]+\\.[^\\s]+");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        show(sender);
        return true;
    }

    private void show(CommandSender sender) {
        if (links.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "There are no links.");
        }
        links.forEach((name, address) -> {
            if (sender instanceof Player player) {
                TextComponent text = new TextComponent(ChatColor.GOLD + name + ChatColor.GRAY + " - " + ChatColor.AQUA
                        + address);
                text.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, address));
                player.spigot().sendMessage(text);
            } else {
                sender.sendMessage(name + " - " + address);
            }
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!event.getPlayer().hasPlayedBefore() && getConfig().getBoolean("on-first-join", true)) {
            getServer().getScheduler().runTaskLater(this, () -> {
                if (event.getPlayer().isOnline()) {
                    show(event.getPlayer());
                }
            }, 60);
        }
    }
}
