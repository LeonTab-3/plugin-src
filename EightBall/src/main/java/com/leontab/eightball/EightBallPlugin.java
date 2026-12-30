package com.leontab.eightball;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class EightBallPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    String answer(String question, long day) {
        List<String> answers = getConfig().getStringList("answers");
        if (answers.isEmpty()) {
            return "The ball is silent.";
        }
        String plain = question.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
        int number = new Random(plain.hashCode() * 31L + day).nextInt(answers.size());
        return ChatColor.translateAlternateColorCodes('&', answers.get(number));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String question = String.join(" ", args);
        if (question.length() < 3) {
            return false;
        }
        Bukkit.broadcastMessage(ChatColor.GRAY + sender.getName() + " asks: " + ChatColor.stripColor(question));
        Bukkit.broadcastMessage(ChatColor.DARK_PURPLE + "Magic ball: " + answer(question,
                LocalDate.now().toEpochDay()));
        return true;
    }
}
