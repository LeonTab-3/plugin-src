package com.leontab.commandaliases;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommandAliasesPlugin extends JavaPlugin implements Listener {

    private final Map<String, List<String>> aliases = new HashMap<>();
    private boolean running; // An alias inside of an alias could never end

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("aliases");
        if (section != null) {
            section.getKeys(false).forEach(name -> aliases.put(name.toLowerCase(Locale.ROOT),
                    section.getStringList(name)));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns the commands for an input without the slash, or null if it is no alias. */
    List<String> expand(String input) {
        String[] words = input.trim().split(" +");
        List<String> commands = aliases.get(words[0].toLowerCase(Locale.ROOT));
        if (commands == null) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (String command : commands) {
            // In one step, so that a word like {2} is not replaced again
            result.add(Pattern.compile("\\{(all|[1-9])}").matcher(command).replaceAll(match -> {
                String word = match.group(1);
                int number = word.equals("all") ? 0 : Integer.parseInt(word);
                return Matcher.quoteReplacement(number == 0
                        ? String.join(" ", List.of(words).subList(1, words.length))
                        : number < words.length ? words[number] : "");
            }).trim());
        }
        return result;
    }

    @EventHandler(ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        List<String> commands = running ? null : expand(event.getMessage().substring(1));
        if (commands != null) {
            event.setCancelled(true);
            running = true;
            try {
                commands.forEach(command -> event.getPlayer().performCommand(command));
            } finally {
                running = false;
            }
        }
    }
}
