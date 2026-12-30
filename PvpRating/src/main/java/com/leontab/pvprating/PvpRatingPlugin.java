package com.leontab.pvprating;

import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PvpRatingPlugin extends JavaPlugin implements Listener {

    private static final int START = 1000;

    private DataFile data;
    private final Map<String, Long> kills = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "ratings.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Points that the winner gets and the loser loses. */
    static int change(int winner, int loser, int k) {
        double expected = 1 / (1 + Math.pow(10, (loser - winner) / 400.0));
        return (int) Math.max(1, Math.round(k * (1 - expected)));
    }

    int rating(OfflinePlayer player) {
        return data.yaml.getInt(player.getUniqueId() + ".rating", START);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player loser = event.getEntity();
        Player winner = loser.getKiller();
        if (winner == null || winner.equals(loser)) {
            return;
        }
        long now = System.currentTimeMillis();
        long pause = Math.max(0, getConfig().getLong("minutes", 10)) * 60_000;
        kills.values().removeIf(time -> now - time >= pause);
        if (pause > 0 && kills.putIfAbsent(winner.getUniqueId() + ">" + loser.getUniqueId(), now) != null) {
            return;
        }
        int step = change(rating(winner), rating(loser), Math.max(1, Math.min(200, getConfig().getInt("k", 32))));
        set(winner, rating(winner) + step);
        set(loser, Math.max(0, rating(loser) - step));
        data.save();
        winner.sendMessage(ChatColor.GREEN + "Your rating: " + rating(winner) + " (+" + step + ")");
        loser.sendMessage(ChatColor.RED + "Your rating: " + rating(loser) + " (-" + step + ")");
    }

    private void set(Player player, int rating) {
        data.yaml.set(player.getUniqueId() + ".rating", rating);
        data.yaml.set(player.getUniqueId() + ".name", player.getName());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1) {
            return false;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("top")) {
            List<String> ids = new ArrayList<>(data.yaml.getKeys(false));
            ids.sort(Comparator.comparingInt((String id) -> -data.yaml.getInt(id + ".rating", START)));
            sender.sendMessage(ChatColor.GOLD + (ids.isEmpty() ? "Nobody has a rating yet." : "The best fighters:"));
            for (int i = 0; i < Math.min(10, ids.size()); i++) {
                sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + data.yaml.getString(ids.get(i) + ".name")
                        + ": " + data.yaml.getInt(ids.get(i) + ".rating"));
            }
            return true;
        }
        Player player = args.length == 1 ? getServer().getPlayerExact(args[0]) : sender instanceof Player own ? own
                : null;
        sender.sendMessage(player == null ? ChatColor.RED + "This player is not online."
                : ChatColor.GOLD + player.getName() + " has a rating of " + rating(player) + ".");
        return true;
    }
}
