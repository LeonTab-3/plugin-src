package com.leontab.horoscope;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

public class HoroscopePlugin extends JavaPlugin {

    private static final String[] MORNING = {"A cave calls your name", "The wind smells like adventure",
            "Somebody thinks about your base", "Your chest wants to be sorted", "A villager will cheat you"};
    private static final String[] ADVICE = {"take more torches than usual", "trust your pickaxe", "stay away from lava",
            "share your bread", "look twice before you jump", "say hello to a stranger"};
    private static final Material[] ITEMS = {Material.CLOCK, Material.CARROT, Material.BUCKET, Material.LANTERN,
            Material.BONE, Material.FEATHER, Material.APPLE, Material.COMPASS};

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "day");
    }

    /** The same player always gets the same answer on one day. */
    static Random stars(UUID player, long day) {
        return new Random(player.getMostSignificantBits() ^ player.getLeastSignificantBits() ^ day * 1_000_003L);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            show(player, LocalDate.now().toEpochDay());
        } else {
            sender.sendMessage("Only players have stars.");
        }
        return true;
    }

    void show(Player player, long day) {
        Random stars = stars(player.getUniqueId(), day);
        int luck = stars.nextInt(5) + 1;
        String item = ITEMS[stars.nextInt(ITEMS.length)].getKey().getKey();
        player.sendMessage(ChatColor.LIGHT_PURPLE + MORNING[stars.nextInt(MORNING.length)] + ", so "
                + ADVICE[stars.nextInt(ADVICE.length)] + ".");
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Luck: " + ChatColor.GOLD + "★".repeat(luck) + ChatColor.GRAY
                + "★".repeat(5 - luck) + ChatColor.LIGHT_PURPLE + "  Lucky item: " + ChatColor.WHITE + item);
        long last = player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.LONG, 0L);
        if (luck >= 4 && last != day) {
            player.getPersistentDataContainer().set(key, PersistentDataType.LONG, day);
            player.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, 12_000, 0));
        }
    }
}
