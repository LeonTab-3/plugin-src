package com.leontab.referral;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.stream.Stream;

public class ReferralPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "used": uuids, "waiting.<uuid>": rewards for friends who were offline

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "referrals.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can be invited.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        List<String> used = data.yaml.getStringList("used");
        String id = player.getUniqueId().toString();
        OfflinePlayer friend = Stream.of(Bukkit.getOfflinePlayers()).filter(other -> args[0].equalsIgnoreCase(
                other.getName())).findFirst().orElse(Bukkit.getPlayerExact(args[0]));
        int minutes = player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 1200;
        if (used.contains(id)) {
            player.sendMessage(ChatColor.RED + "You already named somebody.");
        } else if (minutes > getConfig().getInt("max-minutes", 300)) {
            player.sendMessage(ChatColor.RED + "Only new players can do this.");
        } else if (friend == null || friend.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Name another player who was here before.");
        } else if (used.contains(friend.getUniqueId() + ">" + id)) {
            player.sendMessage(ChatColor.RED + "You invited this player yourself.");
        } else {
            used.add(id);
            // So that two friends cannot name each other
            used.add(id + ">" + friend.getUniqueId());
            data.yaml.set("used", used);
            reward(player, "reward-new");
            Player online = friend.getPlayer();
            if (online != null) {
                reward(online, "reward-friend");
                online.sendMessage(ChatColor.GREEN + player.getName() + " says that you invited them. Thank you!");
            } else {
                String waiting = "waiting." + friend.getUniqueId();
                data.yaml.set(waiting, data.yaml.getInt(waiting) + 1);
            }
            data.save();
            player.sendMessage(ChatColor.GREEN + "Thank you! Both of you get a present.");
        }
        return true;
    }

    private void reward(Player player, String name) {
        ItemStack item = Items.parse(this, getConfig().getString(name, ""));
        if (item != null) {
            Items.give(player, item);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String waiting = "waiting." + player.getUniqueId();
        int count = data.yaml.getInt(waiting);
        if (count > 0) {
            data.yaml.set(waiting, null);
            data.save();
            for (int i = 0; i < count; i++) {
                reward(player, "reward-friend");
            }
            player.sendMessage(ChatColor.GREEN + "Players that you invited joined: " + count + ". Thank you!");
        }
    }
}
