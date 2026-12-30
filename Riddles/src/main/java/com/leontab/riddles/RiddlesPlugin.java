package com.leontab.riddles;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class RiddlesPlugin extends JavaPlugin implements Listener {

    private volatile String question; // null while nothing is asked
    private volatile Set<String> answers = Set.of();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        long ticks = Math.max(1, getConfig().getLong("minutes", 20)) * 1200;
        getServer().getScheduler().runTaskTimer(this, () -> {
            List<String> riddles = getConfig().getStringList("riddles");
            if (!riddles.isEmpty() && !Bukkit.getOnlinePlayers().isEmpty()) {
                ask(riddles.get(ThreadLocalRandom.current().nextInt(riddles.size())));
            }
        }, ticks, ticks);
    }

    void ask(String riddle) {
        int split = riddle.lastIndexOf('=');
        if (split < 0) {
            getLogger().warning("The riddle \"" + riddle + "\" in the config.yml has no answer.");
            return;
        }
        if (question != null) {
            Bukkit.broadcastMessage(ChatColor.GRAY + "Nobody solved the last riddle. The answer was: "
                    + answers.iterator().next());
        }
        answers = new LinkedHashSet<>(List.of(riddle.substring(split + 1).trim().toLowerCase(Locale.ROOT)
                .split("\\|")));
        question = riddle.substring(0, split).trim();
        Bukkit.broadcastMessage(ChatColor.GOLD + "Riddle: " + ChatColor.YELLOW + question);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String text = ChatColor.stripColor(event.getMessage()).trim().toLowerCase(Locale.ROOT).replaceAll("[.!?]+$",
                "");
        if (question != null && answers.contains(text)) {
            getServer().getScheduler().runTask(this, () -> win(event.getPlayer(), text));
        }
    }

    /** Checks again, because two players can answer at the same moment. */
    private void win(Player player, String text) {
        if (question == null || !answers.contains(text)) {
            return;
        }
        question = null;
        Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " solved the riddle: " + text);
        ItemStack prize = Items.parse(this, getConfig().getString("prize", ""));
        if (prize != null) {
            Items.give(player, prize);
        }
    }
}
