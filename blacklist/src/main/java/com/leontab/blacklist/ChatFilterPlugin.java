package com.leontab.blacklist;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class ChatFilterPlugin extends JavaPlugin implements Listener {
    private List<String> blacklistedWords;
    private String discordWebhook;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfigValues();
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    private void loadConfigValues() {
        FileConfiguration config = getConfig();
        // An empty entry would match every message, so it is ignored
        blacklistedWords = config.getStringList("blacklisted-words").stream()
                .map(word -> word.trim().toLowerCase(Locale.ROOT))
                .filter(word -> !word.isEmpty())
                .toList();
        discordWebhook = config.getString("discord-webhook", "");
        if (discordWebhook.contains("YOUR_WEBHOOK_URL")) {
            discordWebhook = "";
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        String message = event.getMessage();
        String lowerCaseMessage = message.toLowerCase(Locale.ROOT);
        for (String word : blacklistedWords) {
            if (lowerCaseMessage.contains(word)) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(ChatColor.RED + "§lThe word you were trying to say is a Blacklisted word so it got censored");
                sendToDiscord(event.getPlayer().getName(), message);
                return;
            }
        }
    }

    private void sendToDiscord(String playerName, String message) {
        if (discordWebhook.isEmpty()) return;
        new BukkitRunnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(discordWebhook);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("POST");
                    connection.setRequestProperty("Content-Type", "application/json");
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(5000);
                    connection.setDoOutput(true);

                    JsonObject payload = new JsonObject();
                    payload.addProperty("content", "Player **" + playerName + "** tried to say: " + message);
                    // Without this, players could ping @everyone on Discord through the filter
                    JsonObject allowedMentions = new JsonObject();
                    allowedMentions.add("parse", new JsonArray());
                    payload.add("allowed_mentions", allowedMentions);
                    try (OutputStream os = connection.getOutputStream()) {
                        byte[] input = payload.toString().getBytes(StandardCharsets.UTF_8);
                        os.write(input, 0, input.length);
                    }

                    int status = connection.getResponseCode();
                    if (status >= 400) {
                        getLogger().warning("Discord webhook answered with HTTP " + status + ".");
                    }
                    connection.disconnect();
                } catch (Exception e) {
                    getLogger().warning("Failed to send message to Discord webhook: " + e.getClass().getSimpleName());
                }
            }
        }.runTaskAsynchronously(this);
    }
}
