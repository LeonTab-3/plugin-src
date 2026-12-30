package com.leontab.cookieclicker;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

class Bakery extends Menu {

    static final int COOKIE = 13;
    static final int FIRST_HELPER = 20;
    private static final long MOST_AWAY = 8 * 3_600_000L;

    enum Helper {
        SPOON(Material.WOODEN_SHOVEL, 15, 0), MOUSE(Material.RABBIT_FOOT, 50, 1), COOK(Material.FURNACE, 400, 8),
        FARM(Material.WHEAT, 4000, 60), FACTORY(Material.BLAST_FURNACE, 50_000, 500);

        final Material material;
        final long price;
        final long perSecond; // The spoon makes your own clicks better instead

        Helper(Material material, long price, long perSecond) {
            this.material = material;
            this.price = price;
            this.perSecond = perSecond;
        }
    }

    private final Player player;
    private final NamespacedKey key;
    final long[] data; // The cookies, the time of the last update and how many of every helper

    Bakery(JavaPlugin plugin, Player player) {
        super(4, "Bakery");
        this.player = player;
        key = new NamespacedKey(plugin, "bakery");
        long[] saved = player.getPersistentDataContainer().get(key, PersistentDataType.LONG_ARRAY);
        data = saved != null && saved.length == 2 + Helper.values().length ? saved : new long[2
                + Helper.values().length];
        long now = System.currentTimeMillis();
        if (data[1] == 0) {
            data[1] = now;
        }
        update(now);
    }

    /** Adds what the helpers have baked since the last time. */
    void update(long now) {
        long seconds = Math.max(0, Math.min(now - data[1], MOST_AWAY)) / 1000;
        if (seconds > 0) {
            data[0] += seconds * perSecond();
            data[1] = now;
        }
        draw();
    }

    private long perSecond() {
        long sum = 0;
        for (Helper helper : Helper.values()) {
            sum += helper.perSecond * data[2 + helper.ordinal()];
        }
        return sum;
    }

    long price(Helper helper) {
        // Every one is 15 percent more expensive than the one before
        return (long) (helper.price * Math.pow(1.15, data[2 + helper.ordinal()]));
    }

    private void draw() {
        set(COOKIE, Material.COOKIE, String.format(Locale.ROOT, "%,d cookies", data[0]),
                ChatColor.GRAY + "" + (1 + data[2]) + " for every click",
                ChatColor.GRAY + "" + perSecond() + " every second");
        for (Helper helper : Helper.values()) {
            String name = helper.name().charAt(0) + helper.name().substring(1).toLowerCase(Locale.ROOT);
            boolean isAffordable = data[0] >= price(helper);
            set(FIRST_HELPER + helper.ordinal(), helper.material, name + ": " + data[2 + helper.ordinal()],
                    (isAffordable ? ChatColor.GREEN : ChatColor.RED) + "Price: " + price(helper) + " cookies",
                    ChatColor.GRAY + (helper == Helper.SPOON ? "One more for every click"
                            : helper.perSecond + " more every second"));
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        int number = slot - FIRST_HELPER;
        if (slot == COOKIE) {
            data[0] += 1 + data[2];
            who.playSound(who.getLocation(), Sound.ENTITY_GENERIC_EAT, 0.3f, 1);
        } else if (number >= 0 && number < Helper.values().length) {
            Helper helper = Helper.values()[number];
            if (data[0] >= price(helper)) {
                data[0] -= price(helper);
                data[2 + number]++;
            }
        }
        draw();
    }

    @Override
    void close(Player who) {
        player.getPersistentDataContainer().set(key, PersistentDataType.LONG_ARRAY, data);
    }
}
