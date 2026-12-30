package com.leontab.playernotes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class PlayerNotesPlugin extends JavaPlugin implements Listener {

    private static final int MAX_NOTES = 20;

    private DataFile data; // The name of the player in small letters, with a list of notes

    @Override
    public void onEnable() {
        data = new DataFile(this, "notes.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || !args[0].matches("\\w{1,16}")) {
            return false;
        }
        String name = args[0].toLowerCase(Locale.ROOT);
        List<String> notes = data.yaml.getStringList(name);
        if (args.length == 1) {
            sender.sendMessage(ChatColor.GOLD + (notes.isEmpty() ? "There are no notes about " : "Notes about ")
                    + args[0] + (notes.isEmpty() ? "." : ":"));
            for (int i = 0; i < notes.size(); i++) {
                sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + ChatColor.WHITE + notes.get(i));
            }
            return true;
        }
        if (args.length == 3 && args[1].equalsIgnoreCase("delete") && args[2].matches("[0-9]{1,2}")) {
            int number = Integer.parseInt(args[2]);
            if (number < 1 || number > notes.size()) {
                sender.sendMessage(ChatColor.RED + "There is no note " + number + ".");
                return true;
            }
            notes.remove(number - 1);
            sender.sendMessage(ChatColor.YELLOW + "The note is gone.");
        } else if (notes.size() >= MAX_NOTES) {
            sender.sendMessage(ChatColor.RED + "There already are " + MAX_NOTES + " notes. Delete one first.");
            return true;
        } else {
            notes.add(LocalDate.now() + " " + sender.getName() + ": "
                    + String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
            sender.sendMessage(ChatColor.GREEN + "The note is saved.");
        }
        data.yaml.set(name, notes.isEmpty() ? null : notes);
        data.save();
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        String name = event.getPlayer().getName();
        int count = data.yaml.getStringList(name.toLowerCase(Locale.ROOT)).size();
        if (count == 0) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("playernotes.use")) {
                player.sendMessage(ChatColor.GRAY + "There are " + count + " notes about " + name + ": /note " + name);
            }
        }
    }
}
