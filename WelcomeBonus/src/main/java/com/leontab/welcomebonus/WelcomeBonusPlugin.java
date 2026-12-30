package com.leontab.welcomebonus;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WelcomeBonusPlugin extends JavaPlugin implements Listener {

    private final Set<UUID> greeted = ConcurrentHashMap.newKeySet(); // Players who already greeted this newbie
    private volatile long until;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!event.getPlayer().hasPlayedBefore()) {
            greeted.clear();
            greeted.add(event.getPlayer().getUniqueId());
            until = System.currentTimeMillis() + Math.max(5, getConfig().getLong("seconds", 60)) * 1000;
        }
    }

    boolean isGreeting(String message) {
        List<String> words = List.of(ChatColor.stripColor(message).toLowerCase(Locale.ROOT).split("[^\\p{L}]+"));
        return getConfig().getStringList("words").stream().anyMatch(words::contains);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (System.currentTimeMillis() < until && isGreeting(event.getMessage())
                && greeted.add(event.getPlayer().getUniqueId())) {
            getServer().getScheduler().runTask(this, () -> {
                ItemStack reward = Items.parse(this, getConfig().getString("reward", ""));
                if (reward != null) {
                    Items.give(event.getPlayer(), reward);
                }
                event.getPlayer().sendMessage(ChatColor.GREEN + "Thank you for being nice!");
            });
        }
    }
}
