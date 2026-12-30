package com.leontab.namefilter;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class NameFilterPlugin extends JavaPlugin implements Listener {

    private static final String DIGITS = "0134578";
    private static final String LETTERS = "oieastb";

    private List<String> words;
    private List<String> allowed;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        words = getConfig().getStringList("words").stream().map(NameFilterPlugin::simplify)
                .filter(word -> !word.isEmpty()).toList();
        allowed = getConfig().getStringList("allowed");
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** "x_4dm1n" becomes "xadmin". */
    static String simplify(String name) {
        StringBuilder simple = new StringBuilder();
        for (char letter : name.toLowerCase(Locale.ROOT).toCharArray()) {
            int digit = DIGITS.indexOf(letter);
            if (digit >= 0) {
                simple.append(LETTERS.charAt(digit));
            } else if (letter != '_') {
                simple.append(letter);
            }
        }
        return simple.toString();
    }

    boolean isForbidden(String name) {
        String simple = simplify(name);
        return allowed.stream().noneMatch(name::equalsIgnoreCase) && words.stream().anyMatch(simple::contains);
    }

    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        if (isForbidden(event.getName())) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "Your name is not allowed on this server.");
        }
    }
}
