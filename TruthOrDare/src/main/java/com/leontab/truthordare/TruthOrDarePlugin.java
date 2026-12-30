package com.leontab.truthordare;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class TruthOrDarePlugin extends JavaPlugin implements Listener {

    private final List<Player> players = new ArrayList<>();
    private Player chosen; // Has to decide now

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void say(String text) {
        players.forEach(player -> player.sendMessage(ChatColor.GOLD + text));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can play.");
            return true;
        }
        if (!command.getName().equals("truthordare")) {
            choose(player, command.getName().equals("truth"));
            return true;
        }
        String action = args.length == 1 ? args[0].toLowerCase(Locale.ROOT) : "";
        boolean isIn = players.contains(player);
        switch (action) {
            case "join" -> {
                if (!isIn) {
                    players.add(player);
                }
                say(player.getName() + " is in the game (" + players.size() + ").");
            }
            case "leave" -> leave(player);
            case "spin" -> {
                if (!isIn || players.size() < 2) {
                    player.sendMessage(ChatColor.RED + (isIn ? "You need more players." : "First join the game."));
                } else if (chosen != null) {
                    player.sendMessage(ChatColor.RED + chosen.getName() + " still has to choose.");
                } else {
                    List<Player> others = players.stream().filter(other -> !other.equals(player)).toList();
                    chosen = others.get(ThreadLocalRandom.current().nextInt(others.size()));
                    say(chosen.getName() + ", truth or dare? /truth or /dare");
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void choose(Player player, boolean isTruth) {
        if (!player.equals(chosen)) {
            player.sendMessage(ChatColor.RED + "It is not your turn.");
            return;
        }
        chosen = null;
        List<String> texts = getConfig().getStringList(isTruth ? "truths" : "dares");
        say(player.getName() + (isTruth ? " tells the truth: " : " has to do this: ") + ChatColor.WHITE
                + (texts.isEmpty() ? "whatever the others say"
                : texts.get(ThreadLocalRandom.current().nextInt(texts.size()))));
    }

    private void leave(Player player) {
        if (players.contains(player)) {
            say(player.getName() + " left the game.");
            players.remove(player);
            if (player.equals(chosen)) {
                chosen = null;
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        leave(event.getPlayer());
    }
}
