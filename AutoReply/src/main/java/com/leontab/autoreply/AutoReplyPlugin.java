package com.leontab.autoreply;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AutoReplyPlugin extends JavaPlugin implements Listener {

    private final Map<List<String>, String> answers = new LinkedHashMap<>();
    private final Map<String, Long> lastTimes = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("answers");
        if (section != null) {
            for (Map.Entry<String, Object> entry : section.getValues(false).entrySet()) {
                answers.put(List.of(entry.getKey().toLowerCase(Locale.ROOT).split("\\+")),
                        ChatColor.translateAlternateColorCodes('&', String.valueOf(entry.getValue())));
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns the answer with all words in the message, or null. */
    String findAnswer(String message) {
        Set<String> words = new HashSet<>(List.of(message.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N} ]", " ").trim().split(" +")));
        return answers.entrySet().stream().filter(entry -> words.containsAll(entry.getKey())).map(Map.Entry::getValue)
                .findFirst().orElse(null);
    }

    boolean isReady(String answer, long now) {
        long wait = Math.max(0, getConfig().getLong("cooldown", 30)) * 1000;
        Long last = lastTimes.get(answer);
        if (last != null && now - last < wait) {
            return false;
        }
        lastTimes.put(answer, now);
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String answer = findAnswer(event.getMessage());
        if (answer != null && isReady(answer, System.currentTimeMillis())) {
            // One moment later, so that the answer stands below the question
            getServer().getScheduler().runTaskLater(this,
                    () -> Bukkit.broadcastMessage(ChatColor.AQUA + "[Help] " + ChatColor.WHITE + answer), 10);
        }
    }
}
