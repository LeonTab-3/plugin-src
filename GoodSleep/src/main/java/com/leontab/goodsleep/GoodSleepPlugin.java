package com.leontab.goodsleep;

import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class GoodSleepPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Whoever leaves the bed at night did not sleep well. */
    static boolean isMorning(long time) {
        return time < 1000 || time > 23_000;
    }

    void wakeUp(Player player, long time) {
        if (!isMorning(time)) {
            return;
        }
        for (String text : getConfig().getStringList("effects")) {
            String[] parts = text.trim().split(" +");
            PotionEffectType type = PotionEffectType.getByName(parts[0]);
            if (type == null || parts.length != 3 || !parts[1].matches("[1-9][0-9]{0,4}")
                    || !parts[2].matches("[1-9]")) {
                getLogger().warning("The effect \"" + text + "\" in the config.yml is wrong.");
                continue;
            }
            player.addPotionEffect(new PotionEffect(type, Integer.parseInt(parts[1]) * 20,
                    Integer.parseInt(parts[2]) - 1));
        }
        if (getConfig().getBoolean("heal", true)) {
            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        }
        player.sendMessage(ChatColor.YELLOW + "Good morning! You slept well.");
    }

    @EventHandler
    public void onWakeUp(PlayerBedLeaveEvent event) {
        // The night is skipped after the event
        getServer().getScheduler().runTaskLater(this, () -> {
            if (event.getPlayer().isOnline() && !event.getPlayer().isDead()) {
                wakeUp(event.getPlayer(), event.getPlayer().getWorld().getTime());
            }
        }, 2);
    }
}
