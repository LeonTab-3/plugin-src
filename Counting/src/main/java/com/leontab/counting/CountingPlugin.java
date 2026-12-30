package com.leontab.counting;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class CountingPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "number", "last" and "record"

    @Override
    public void onEnable() {
        data = new DataFile(this, "counting.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.YELLOW + "The next number is " + (data.yaml.getInt("number") + 1)
                + ". The record is " + data.yaml.getInt("record") + ".");
        return true;
    }

    // The chat runs in another thread, so the number is checked in the next tick
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String text = event.getMessage().trim();
        if (text.matches("[1-9][0-9]{0,8}")) {
            Player player = event.getPlayer();
            getServer().getScheduler().runTask(this, () -> count(player, Integer.parseInt(text)));
        }
    }

    void count(Player player, int number) {
        int next = data.yaml.getInt("number") + 1;
        // Somebody may just want to tell a number
        if (Math.abs(number - next) > 10) {
            return;
        }
        boolean isTwice = player.getUniqueId().toString().equals(data.yaml.getString("last"));
        if (number == next && !isTwice) {
            data.yaml.set("number", number);
            data.yaml.set("last", player.getUniqueId().toString());
            data.yaml.set("record", Math.max(number, data.yaml.getInt("record")));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1 + number % 10 / 10f);
            if (number % 50 == 0) {
                getServer().broadcastMessage(ChatColor.GOLD + "You have counted to " + number + "!");
            }
        } else if (next > 1) {
            data.yaml.set("number", null);
            data.yaml.set("last", null);
            getServer().broadcastMessage(ChatColor.RED + player.getName() + (number == next ? " counted twice."
                    : " wrote " + number + " instead of " + next + ".") + " Begin again with 1!");
        }
        data.save();
    }
}
