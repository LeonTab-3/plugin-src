package com.leontab.targetpractice;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/** The best result of a player. It is saved together with the player. */
class Record {

    private final NamespacedKey key;
    private final boolean lowIsGood;

    Record(JavaPlugin plugin, boolean lowIsGood) {
        key = new NamespacedKey(plugin, "record");
        this.lowIsGood = lowIsGood;
    }

    /** Returns 0 without a record. */
    int get(Player player) {
        return player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    /** Saves the result if it is the best one and tells the player. */
    void add(Player player, int result) {
        int old = get(player);
        if (old == 0 || (lowIsGood ? result < old : result > old)) {
            player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, result);
            player.sendMessage(ChatColor.GOLD + "This is your new record!");
        } else {
            player.sendMessage(ChatColor.GRAY + "Your record: " + old);
        }
    }
}
