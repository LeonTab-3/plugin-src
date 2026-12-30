package com.leontab.hangman;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class HangmanPlugin extends JavaPlugin {

    private final Set<Character> guessed = new TreeSet<>();
    private String word;
    private int mistakes;
    private int maxMistakes;
    private ItemStack reward;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxMistakes = Math.max(1, getConfig().getInt("mistakes", 8));
        String text = getConfig().getString("reward", "");
        reward = text.isBlank() ? null : Items.parse(this, text);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1) {
            return false;
        }
        if (args.length == 0) {
            if (word == null) {
                List<String> words = getConfig().getStringList("words").stream().map(text ->
                        text.toLowerCase(Locale.ROOT))
                        .filter(text -> text.matches("[a-z]{2,}")).toList();
                if (words.isEmpty()) {
                    sender.sendMessage(ChatColor.RED + "There are no words in the config.yml.");
                    return true;
                }
                start(words.get(ThreadLocalRandom.current().nextInt(words.size())));
            } else {
                sender.sendMessage(show());
            }
        } else if (word == null) {
            sender.sendMessage(ChatColor.RED + "Start a round first with /hangman.");
        } else {
            guess(sender, args[0].toLowerCase(Locale.ROOT));
        }
        return true;
    }

    void start(String newWord) {
        word = newWord;
        mistakes = 0;
        guessed.clear();
        Bukkit.broadcastMessage(ChatColor.GOLD + "Hangman! Guess with /hangman <letter or word>.");
        Bukkit.broadcastMessage(show());
    }

    private String show() {
        String hidden = word.chars().mapToObj(letter -> guessed.contains((char) letter) ? "" + (char) letter : "_")
                .collect(Collectors.joining(" "));
        return ChatColor.YELLOW + hidden + ChatColor.GRAY + "  (" + (maxMistakes - mistakes) + " mistakes left"
                + (guessed.isEmpty() ? ")" : ", tried: "
                + guessed.stream().map(String::valueOf).collect(Collectors.joining(" ")) + ")");
    }

    private void guess(CommandSender sender, String text) {
        boolean isRight;
        if (text.length() == 1) {
            if (!text.matches("[a-z]") || !guessed.add(text.charAt(0))) {
                sender.sendMessage(ChatColor.RED + "Choose a new letter.");
                return;
            }
            isRight = word.contains(text);
        } else {
            isRight = word.equals(text);
        }
        if (text.equals(word) || word.chars().allMatch(letter -> guessed.contains((char) letter))) {
            Bukkit.broadcastMessage(ChatColor.GREEN + sender.getName() + " found the word: " + word);
            if (reward != null && sender instanceof Player player) {
                Items.give(player, reward);
            }
            word = null;
            return;
        }
        mistakes += isRight ? 0 : 1;
        if (mistakes >= maxMistakes) {
            Bukkit.broadcastMessage(ChatColor.RED + "The man hangs. The word was " + word + ".");
            word = null;
            return;
        }
        Bukkit.broadcastMessage(ChatColor.WHITE + sender.getName() + " says " + text + ". " + show());
    }
}
