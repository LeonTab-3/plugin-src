package com.leontab.wordguess;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class WordGuessPlugin extends JavaPlugin implements Listener {

    private static final int LENGTH = 5;
    private static final int TRIES = 6;

    private static class Round {
        private final long day;
        private final List<String> shown = new ArrayList<>();
        private boolean won;

        private Round(long day) {
            this.day = day;
        }
    }

    private final Map<UUID, Round> rounds = new HashMap<>();
    private List<String> words;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        words = getConfig().getStringList("words").stream().map(word -> word.toLowerCase(Locale.ROOT))
                .filter(word -> word.matches("[a-z]{" + LENGTH + "}")).toList();
        if (words.isEmpty()) {
            getLogger().warning("There are no words with five letters in the config.yml.");
            words = List.of("stone");
        }
    }

    /** Everybody has the same word on the same day. */
    String wordOf(long day) {
        return words.get(new Random(day * 7919).nextInt(words.size()));
    }

    /** Colors the letters. A letter only gets as many colors as it is in the word. */
    static String color(String word, String guess) {
        ChatColor[] colors = new ChatColor[LENGTH];
        List<Character> left = new ArrayList<>();
        for (int i = 0; i < LENGTH; i++) {
            if (word.charAt(i) == guess.charAt(i)) {
                colors[i] = ChatColor.GREEN;
            } else {
                left.add(word.charAt(i));
            }
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            if (colors[i] == null) {
                colors[i] = left.remove((Character) guess.charAt(i)) ? ChatColor.YELLOW : ChatColor.GRAY;
            }
            text.append(colors[i]).append(Character.toUpperCase(guess.charAt(i)));
        }
        return text.toString();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can play.");
            return true;
        }
        if (args.length > 1) {
            return false;
        }
        long day = LocalDate.now().toEpochDay();
        Round round = rounds.compute(player.getUniqueId(), (id, old) -> old == null || old.day != day ? new Round(day)
                : old);
        if (args.length == 0) {
            player.sendMessage(ChatColor.GOLD + "The word of today has five letters. Guess with /wordguess <word>.");
            round.shown.forEach(player::sendMessage);
            return true;
        }
        String guess = args[0].toLowerCase(Locale.ROOT);
        if (round.won || round.shown.size() >= TRIES) {
            player.sendMessage(ChatColor.RED + "You already played today. Tomorrow there is a new word.");
        } else if (!guess.matches("[a-z]{" + LENGTH + "}")) {
            player.sendMessage(ChatColor.RED + "The word has five letters.");
        } else {
            guess(player, round, wordOf(day), guess);
        }
        return true;
    }

    private void guess(Player player, Round round, String word, String guess) {
        round.shown.add(color(word, guess));
        player.sendMessage(round.shown.get(round.shown.size() - 1));
        if (word.equals(guess)) {
            round.won = true;
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " found the word of today with "
                    + round.shown.size() + " tries!");
        } else if (round.shown.size() == TRIES) {
            player.sendMessage(ChatColor.RED + "No more tries. The word was " + word + ".");
        }
    }
}
