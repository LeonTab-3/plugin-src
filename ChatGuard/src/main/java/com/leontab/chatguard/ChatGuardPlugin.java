package com.leontab.chatguard;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatGuardPlugin extends JavaPlugin implements Listener {

    private static final Pattern LINK = Pattern.compile(
            "(?i)\\b((?:[a-z0-9-]+\\.)+(?:com|net|org|de|gg|io|eu|me|tv|xyz|info|shop|link|fun|club)"
                    + "|\\d{1,3}(?:\\.\\d{1,3}){3})(?::\\d{2,5})?\\b");
    private static final int MIN_LETTERS = 6;

    private record Message(String text, long time) {
    }

    private final Map<UUID, Message> last = new ConcurrentHashMap<>();
    private int maxCapitals;
    private long repeatMillis;
    private boolean blockLinks;
    private List<String> allowedLinks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxCapitals = getConfig().getInt("max-capitals", 60);
        repeatMillis = getConfig().getLong("repeat-seconds", 30) * 1000;
        blockLinks = getConfig().getBoolean("block-links", true);
        allowedLinks = getConfig().getStringList("allowed-links").stream().map(link -> link.toLowerCase(Locale.ROOT))
                .toList();
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean isShouting(String text, int maxCapitals) {
        long letters = text.chars().filter(Character::isLetter).count();
        long capitals = text.chars().filter(Character::isUpperCase).count();
        return letters >= MIN_LETTERS && capitals * 100 > letters * maxCapitals;
    }

    static boolean hasForbiddenLink(String text, List<String> allowed) {
        Matcher matcher = LINK.matcher(text);
        while (matcher.find()) {
            String address = matcher.group(1).toLowerCase(Locale.ROOT);
            if (allowed.stream().noneMatch(link -> address.equals(link) || address.endsWith("." + link))) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("chatguard.bypass")) {
            return;
        }
        String text = event.getMessage();
        long now = System.currentTimeMillis();
        Message before = last.get(player.getUniqueId());
        if (blockLinks && hasForbiddenLink(text, allowedLinks)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Please do not send links.");
        } else if (before != null && before.text().equalsIgnoreCase(text) && now - before.time() < repeatMillis) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You already said that.");
        } else {
            last.put(player.getUniqueId(), new Message(text, now));
            if (isShouting(text, maxCapitals)) {
                event.setMessage(text.toLowerCase(Locale.ROOT));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        last.remove(event.getPlayer().getUniqueId());
    }
}
