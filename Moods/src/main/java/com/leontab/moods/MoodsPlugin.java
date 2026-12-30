package com.leontab.moods;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Set;

public class MoodsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "mood");
        getServer().getPluginManager().registerEvents(this, this);
        Bukkit.getOnlinePlayers().forEach(this::show);
    }

    private Set<String> moods() {
        ConfigurationSection section = getConfig().getConfigurationSection("moods");
        return section == null ? Set.of() : section.getKeys(false);
    }

    private void show(Player player) {
        String mood = player.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (mood != null && moods().contains(mood)) {
            player.setPlayerListName(player.getName() + " "
                    + ChatColor.translateAlternateColorCodes('&', getConfig().getString("moods." + mood, "")));
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The console has no feelings.");
            return true;
        }
        String mood = args.length == 1 ? args[0].toLowerCase(Locale.ROOT) : "";
        if (mood.equals("off")) {
            player.getPersistentDataContainer().remove(key);
            player.setPlayerListName(null);
            player.sendMessage(ChatColor.YELLOW + "Nobody sees your mood anymore.");
        } else if (moods().contains(mood)) {
            player.getPersistentDataContainer().set(key, PersistentDataType.STRING, mood);
            show(player);
            player.sendMessage(ChatColor.GREEN + "Everybody sees it in the player list.");
        } else {
            player.sendMessage(ChatColor.YELLOW + "Choose one: /mood <" + String.join("|", moods()) + "|off>");
        }
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        show(event.getPlayer());
    }
}
