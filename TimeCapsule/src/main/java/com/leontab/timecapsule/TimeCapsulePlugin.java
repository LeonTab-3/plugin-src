package com.leontab.timecapsule;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class TimeCapsulePlugin extends JavaPlugin {

    private static final long WEEK = 7L * 86_400_000;

    private DataFile data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "capsules.yml");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have items.");
            return true;
        }
        if (args.length > 1) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (args.length == 0) {
            list(player, now);
        } else if (args[0].equalsIgnoreCase("open")) {
            open(player, now);
        } else {
            bury(player, Times.parse(args[0]), now);
        }
        return true;
    }

    private ConfigurationSection capsules(Player player) {
        ConfigurationSection section = data.yaml.getConfigurationSection(player.getUniqueId().toString());
        return section != null ? section : data.yaml.createSection(player.getUniqueId().toString());
    }

    private void list(Player player, long now) {
        ConfigurationSection capsules = capsules(player);
        if (capsules.getKeys(false).isEmpty()) {
            player.sendMessage(ChatColor.YELLOW + "You have no capsule. Hold an item and use /capsule 7d.");
        }
        for (String number : capsules.getKeys(false)) {
            ItemStack item = capsules.getItemStack(number + ".item");
            long left = capsules.getLong(number + ".until") - now;
            player.sendMessage(ChatColor.GOLD + "" + item.getAmount() + "x "
                    + item.getType().getKey().getKey().replace('_', ' ') + ": " + ChatColor.WHITE
                    + (left <= 0 ? "ready, use /capsule open" : Times.format(left)));
        }
    }

    void bury(Player player, long time, long now) {
        ItemStack item = player.getInventory().getItemInMainHand();
        ConfigurationSection capsules = capsules(player);
        long most = Math.max(1, getConfig().getLong("max-days", 365));
        if (time <= 0 || time > most * 86_400_000) {
            player.sendMessage(ChatColor.RED + "Write the time like 12h or 7d. " + most + " days are the most.");
        } else if (item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold something in your hand.");
        } else if (capsules.getKeys(false).size() >= Math.max(1, getConfig().getInt("max-capsules", 5))) {
            player.sendMessage(ChatColor.RED + "You already have enough capsules.");
        } else {
            int number = 1;
            while (capsules.contains("" + number)) {
                number++;
            }
            capsules.set(number + ".item", item.clone());
            capsules.set(number + ".until", now + time);
            capsules.set(number + ".bonus", time / WEEK);
            data.save();
            player.getInventory().setItemInMainHand(null);
            player.sendMessage(ChatColor.GREEN + "Buried for " + Times.format(time) + ".");
        }
    }

    void open(Player player, long now) {
        ConfigurationSection capsules = capsules(player);
        int count = 0;
        for (String number : capsules.getKeys(false)) {
            if (capsules.getLong(number + ".until") <= now) {
                ItemStack item = capsules.getItemStack(number + ".item");
                int bonus = capsules.getInt(number + ".bonus");
                capsules.set(number, null);
                Items.give(player, item);
                Diamonds.give(player, bonus);
                count++;
            }
        }
        if (count > 0) {
            data.save();
        }
        player.sendMessage(count == 0 ? ChatColor.RED + "No capsule is ready."
                : ChatColor.GREEN + "You opened " + count + (count == 1 ? " capsule." : " capsules."));
    }
}
