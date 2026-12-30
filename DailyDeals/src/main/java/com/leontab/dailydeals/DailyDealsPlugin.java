package com.leontab.dailydeals;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class DailyDealsPlugin extends JavaPlugin {

    record Offer(ItemStack item, int price) {
    }

    private static final int SHOWN = 5;

    private final List<Offer> offers = new ArrayList<>();
    private final Map<String, Integer> bought = new HashMap<>(); // "<day> <uuid> <number>"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String line : getConfig().getStringList("offers")) {
            String[] parts = line.split("=");
            ItemStack item = Items.parse(this, parts[0]);
            if (parts.length != 2 || !parts[1].trim().matches("[1-9][0-9]{0,3}")) {
                getLogger().warning("The offer \"" + line + "\" in the config.yml is wrong.");
            } else if (item != null) {
                offers.add(new Offer(item, Integer.parseInt(parts[1].trim())));
            }
        }
        Menu.register(this);
    }

    /** Everybody sees the same offers on the same day, also after a restart. */
    List<Offer> offersOf(long day) {
        List<Offer> mixed = new ArrayList<>(offers);
        Collections.shuffle(mixed, new Random(day * 31));
        return mixed.subList(0, Math.min(SHOWN, mixed.size()));
    }

    private static class Shop extends Menu {

        private final DailyDealsPlugin plugin;
        private final long day;
        private final List<Offer> offers;

        private Shop(DailyDealsPlugin plugin, long day) {
            super(3, "Offers of today");
            this.plugin = plugin;
            this.day = day;
            offers = plugin.offersOf(day);
            for (int i = 0; i < offers.size(); i++) {
                Offer offer = offers.get(i);
                set(11 + i, offer.item().getType(), offer.item().getAmount() + " "
                        + offer.item().getType().getKey().getKey().replace('_', ' '),
                        ChatColor.AQUA + "" + offer.price() + " diamonds");
            }
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            int number = slot - 11;
            if (number >= 0 && number < offers.size()) {
                plugin.buy(player, day, number, offers.get(number));
            }
        }
    }

    void buy(Player player, long day, int number, Offer offer) {
        bought.keySet().removeIf(key -> !key.startsWith(day + " "));
        String key = day + " " + player.getUniqueId() + " " + number;
        int uses = Math.max(1, getConfig().getInt("uses", 3));
        if (bought.getOrDefault(key, 0) >= uses) {
            player.sendMessage(ChatColor.RED + "You already bought this " + uses + " times today.");
        } else if (Diamonds.take(player, offer.price())) {
            bought.merge(key, 1, Integer::sum);
            Items.give(player, offer.item());
            player.sendMessage(ChatColor.GREEN + "Bought for " + offer.price() + " diamonds.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Shop(this, LocalDate.now().toEpochDay()).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
