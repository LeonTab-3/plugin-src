package com.leontab.diary;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DiaryPlugin extends JavaPlugin {

    private static final int PAGE = 10;

    private DataFile data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "diaries.yml");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a diary.");
            return true;
        }
        String text = ChatColor.stripColor(String.join(" ", args)).trim();
        String path = player.getUniqueId().toString();
        List<String> entries = data.yaml.getStringList(path);
        if (text.isEmpty() || text.matches("[1-9][0-9]{0,3}")) {
            show(player, entries, text.isEmpty() ? 1 : Integer.parseInt(text));
        } else if (text.equalsIgnoreCase("delete")) {
            if (entries.isEmpty()) {
                player.sendMessage(ChatColor.RED + "Your diary is empty.");
                return true;
            }
            entries.remove(entries.size() - 1);
            data.yaml.set(path, entries.isEmpty() ? null : entries);
            data.save();
            player.sendMessage(ChatColor.YELLOW + "The last entry is gone.");
        } else {
            Location place = player.getLocation();
            entries.add(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " (" + place.getBlockX()
                    + " "
                    + place.getBlockY() + " " + place.getBlockZ() + ") " + text);
            // The oldest ones make room
            while (entries.size() > Math.max(1, getConfig().getInt("max-entries", 200))) {
                entries.remove(0);
            }
            data.yaml.set(path, entries);
            data.save();
            player.sendMessage(ChatColor.GREEN + "It is in your diary.");
        }
        return true;
    }

    private static void show(Player player, List<String> entries, int page) {
        int end = entries.size() - (page - 1) * PAGE;
        if (end <= 0) {
            player.sendMessage(ChatColor.YELLOW + (entries.isEmpty()
                    ? "Your diary is empty. Write /diary and a sentence."
                    : "There is no page " + page + "."));
            return;
        }
        for (String entry : entries.subList(Math.max(0, end - PAGE), end)) {
            player.sendMessage(ChatColor.GRAY + entry);
        }
    }
}
