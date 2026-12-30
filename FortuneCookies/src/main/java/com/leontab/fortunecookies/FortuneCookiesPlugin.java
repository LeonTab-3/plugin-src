package com.leontab.fortunecookies;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class FortuneCookiesPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        List<String> messages = getConfig().getStringList("messages");
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (event.getItem().getType() == Material.COOKIE && !messages.isEmpty()
                && random.nextDouble(100) < getConfig().getDouble("chance", 25)) {
            Player player = event.getPlayer();
            player.sendMessage(ChatColor.GOLD + "There is a message in the cookie: " + ChatColor.ITALIC
                    + messages.get(random.nextInt(messages.size())));
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1, 1);
        }
    }
}
