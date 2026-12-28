package com.leontab.ranks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RanksPlugin extends JavaPlugin implements Listener {

    private static final int TICKS_PER_HOUR = 20 * 60 * 60;

    private final Map<String, Double> earned = new LinkedHashMap<>(); // Rank -> hours
    private final Map<String, ChatColor> colors = new LinkedHashMap<>();
    // Chat messages arrive on other threads, which must not read the data of players
    private final Map<UUID, String> current = new ConcurrentHashMap<>();
    private NamespacedKey specialKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        specialKey = new NamespacedKey(this, "special");
        ConfigurationSection hours = getConfig().getConfigurationSection("earned");
        if (hours != null) {
            hours.getKeys(false).forEach(rank -> earned.put(rank, hours.getDouble(rank)));
        }
        ConfigurationSection names = getConfig().getConfigurationSection("colors");
        if (names != null) {
            for (String rank : names.getKeys(false)) {
                try {
                    colors.put(rank, ChatColor.valueOf(names.getString(rank, "").toUpperCase(Locale.ROOT)));
                } catch (IllegalArgumentException e) {
                    getLogger().warning("There is no color " + names.getString(rank) + ", see the config.yml.");
                    colors.put(rank, ChatColor.WHITE);
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::checkRanks, 20 * 60, 20 * 60);
        Bukkit.getOnlinePlayers().forEach(player -> current.put(player.getUniqueId(), findRank(player)));
    }

    /** Returns an empty text if the player has no rank. */
    private String findRank(Player player) {
        String special = player.getPersistentDataContainer().get(specialKey, PersistentDataType.STRING);
        // The rank may have been removed from the config.yml
        if (special != null && colors.containsKey(special)) {
            return special;
        }
        double hours = (double) player.getStatistic(Statistic.PLAY_ONE_MINUTE) / TICKS_PER_HOUR; // Counts ticks
        String best = "";
        for (Map.Entry<String, Double> rank : earned.entrySet()) {
            if (hours >= rank.getValue() && (best.isEmpty() || rank.getValue() > earned.get(best))) {
                best = rank.getKey();
            }
        }
        return best;
    }

    String rankOf(Player player) {
        return current.getOrDefault(player.getUniqueId(), "");
    }

    private String colored(String rank) {
        return colors.getOrDefault(rank, ChatColor.WHITE) + rank;
    }

    private void checkRanks() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            String rank = findRank(player);
            if (!rank.equals(current.put(player.getUniqueId(), rank)) && !rank.isEmpty()) {
                Bukkit.broadcastMessage(ChatColor.YELLOW + player.getName() + " now has the rank " + colored(rank)
                        + ChatColor.YELLOW + "!");
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                String rank = rankOf(player);
                player.sendMessage(ChatColor.YELLOW + (rank.isEmpty() ? "You have no rank."
                        : "Your rank is " + colored(rank) + ChatColor.YELLOW + "."));
            } else {
                sender.sendMessage("Only players have a rank.");
            }
            return true;
        }
        boolean set = args[0].equalsIgnoreCase("set");
        if (args.length != (set ? 3 : 2) || !set && !args[0].equalsIgnoreCase("reset")) {
            return false;
        }
        if (!sender.hasPermission("ranks.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + args[1] + " is not online.");
            return true;
        }
        if (set) {
            String rank = colors.keySet().stream().filter(name -> name.equalsIgnoreCase(args[2])).findAny().orElse(null);
            if (rank == null) {
                sender.sendMessage(ChatColor.RED + "The ranks are " + String.join(", ", colors.keySet()) + ".");
                return true;
            }
            target.getPersistentDataContainer().set(specialKey, PersistentDataType.STRING, rank);
        } else {
            target.getPersistentDataContainer().remove(specialKey);
        }
        current.put(target.getUniqueId(), findRank(target));
        sender.sendMessage(ChatColor.GREEN + target.getName() + " now has the rank " + colored(rankOf(target))
                + ChatColor.GREEN + ".");
        return true;
    }

    // Late, so that the rank stands in front of a clan tag
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String rank = rankOf(event.getPlayer());
        if (!rank.isEmpty()) {
            // A percent sign has a special meaning in the format
            event.setFormat(ChatColor.GRAY + "[" + colored(rank).replace("%", "%%") + ChatColor.GRAY + "] "
                    + ChatColor.RESET + event.getFormat());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        current.put(event.getPlayer().getUniqueId(), findRank(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        current.remove(event.getPlayer().getUniqueId());
    }
}
