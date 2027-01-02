package com.leontab.dreams;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class DreamsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMorning(TimeSkipEvent event) {
        if (event.getSkipReason() != TimeSkipEvent.SkipReason.NIGHT_SKIP) {
            return;
        }
        for (Player player : event.getWorld().getPlayers()) {
            if (player.isSleeping()) {
                boolean isBad = ThreadLocalRandom.current().nextInt(100) < getConfig().getInt("nightmare-percent", 20);
                List<String> dreams = getConfig().getStringList(isBad ? "nightmares" : "dreams");
                if (!dreams.isEmpty()) {
                    String dream = dreams.get(ThreadLocalRandom.current().nextInt(dreams.size()));
                    getServer().getScheduler().runTaskLater(this, () -> dream(player, dream, isBad), 20);
                }
            }
        }
    }

    void dream(Player player, String line, boolean isBad) {
        String[] parts = line.split("\\|", 2);
        player.sendMessage((isBad ? ChatColor.DARK_RED + "You had a nightmare: " : ChatColor.LIGHT_PURPLE
                + "You had a dream: ") + ChatColor.GRAY + parts[0].trim());
        PotionEffect effect = parts.length == 2 ? read(parts[1]) : null;
        if (effect != null) {
            player.addPotionEffect(effect);
        }
    }

    /** Reads something like "SPEED 120". */
    private PotionEffect read(String text) {
        String[] words = text.trim().split("\\s+");
        PotionEffectType type = PotionEffectType.getByKey(NamespacedKey.minecraft(words[0].toLowerCase(Locale.ROOT)));
        if (type != null && words.length == 2 && words[1].matches("\\d{1,4}")) {
            return new PotionEffect(type, Integer.parseInt(words[1]) * 20, 0);
        }
        getLogger().warning("The effect \"" + text.trim() + "\" in the config.yml is wrong.");
        return null;
    }
}
