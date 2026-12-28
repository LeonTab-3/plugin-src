package com.leontab.showitem;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ShowItemPlugin extends JavaPlugin implements Listener {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\[item]", Pattern.CASE_INSENSITIVE);

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Early, so that chat filters also check the names of items
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Matcher matcher = PLACEHOLDER.matcher(event.getMessage());
        if (!matcher.find()) {
            return;
        }
        // Only once, otherwise the message would become too long
        event.setMessage(matcher.replaceFirst(Matcher.quoteReplacement(
                describe(event.getPlayer().getInventory().getItemInMainHand()))));
    }

    static String describe(ItemStack item) {
        if (item.getType().isAir()) {
            return ChatColor.GRAY + "[nothing]" + ChatColor.RESET;
        }
        ItemMeta meta = item.getItemMeta();
        StringBuilder text = new StringBuilder().append(ChatColor.AQUA).append('[');
        if (item.getAmount() > 1) {
            text.append(item.getAmount()).append("x ");
        }
        text.append(meta.hasDisplayName() ? ChatColor.stripColor(meta.getDisplayName())
                : pretty(item.getType().getKey().getKey()));
        if (meta.hasEnchants()) {
            text.append(meta.getEnchants().entrySet().stream()
                    .map(entry -> pretty(entry.getKey().getKey().getKey()) + " " + entry.getValue()).sorted()
                    .collect(Collectors.joining(", ", " with ", "")));
        }
        return text.append(']').append(ChatColor.RESET).toString();
    }

    /** "diamond_sword" becomes "Diamond Sword". */
    private static String pretty(String key) {
        return Stream.of(key.split("_")).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
