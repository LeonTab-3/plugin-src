package com.leontab.advancementrewards;

import io.papermc.paper.advancement.AdvancementDisplay;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class AdvancementRewardsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    int rewardFor(String kind) {
        return Math.max(0, Math.min(640, getConfig().getInt(kind.toLowerCase(Locale.ROOT))));
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        // Recipes are advancements without a picture, nobody sees them
        AdvancementDisplay display = event.getAdvancement().getDisplay();
        if (display == null || !display.doesAnnounceToChat()) {
            return;
        }
        int diamonds = rewardFor(display.frame().name());
        if (diamonds > 0) {
            Diamonds.give(event.getPlayer(), diamonds);
            event.getPlayer().sendMessage(ChatColor.AQUA + "You get " + diamonds + " diamonds for this advancement.");
        }
    }
}
