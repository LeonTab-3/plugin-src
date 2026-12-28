package com.leontab.sidebar;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SidebarPlugin extends JavaPlugin implements Listener {

    private static final int MAX_LINES = 15;
    private static final int TICKS_PER_HOUR = 20 * 60 * 60;

    /** The board of one player and the lines that are on it right now. */
    private static class Board {
        private final Scoreboard scoreboard;
        private final Objective objective;
        private List<String> lines = List.of();

        Board(Scoreboard scoreboard, Objective objective) {
            this.scoreboard = scoreboard;
            this.objective = objective;
        }
    }

    private final Map<UUID, Board> boards = new HashMap<>();
    private NamespacedKey hiddenKey;
    private String title;
    private List<String> template;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        hiddenKey = new NamespacedKey(this, "hidden");
        title = color(getConfig().getString("title", "Server"));
        template = getConfig().getStringList("lines");
        if (template.size() > MAX_LINES) {
            getLogger().warning("Only the first " + MAX_LINES + " lines in the config.yml fit on the screen.");
            template = template.subList(0, MAX_LINES);
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::update), 20, 20);
        Bukkit.getOnlinePlayers().forEach(this::showIfWanted);
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(this::hide);
    }

    private static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    List<String> linesOf(Player player) {
        Board board = boards.get(player.getUniqueId());
        return board == null ? List.of() : board.lines;
    }

    private boolean isHidden(Player player) {
        return player.getPersistentDataContainer().has(hiddenKey, PersistentDataType.BYTE);
    }

    private void showIfWanted(Player player) {
        // A board from another plugin or a game stays
        if (isHidden(player) || !player.getScoreboard().equals(Bukkit.getScoreboardManager().getMainScoreboard())) {
            return;
        }
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = scoreboard.registerNewObjective("sidebar", Criteria.DUMMY, title);
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        boards.put(player.getUniqueId(), new Board(scoreboard, objective));
        update(player);
        player.setScoreboard(scoreboard);
    }

    private void hide(Player player) {
        Board board = boards.remove(player.getUniqueId());
        if (board != null && player.getScoreboard().equals(board.scoreboard)) {
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    private void update(Player player) {
        Board board = boards.get(player.getUniqueId());
        if (board == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (String line : template) {
            StringBuilder text = new StringBuilder(color(fill(line, player)));
            // Two equal lines would become one, so an invisible color code makes them different
            while (lines.contains(text.toString())) {
                text.append(ChatColor.RESET);
            }
            lines.add(text.toString());
        }
        // Only what changed is sent, so the sidebar does not flicker
        for (String old : board.lines) {
            if (!lines.contains(old)) {
                board.scoreboard.resetScores(old);
            }
        }
        for (int i = 0; i < lines.size(); i++) {
            board.objective.getScore(lines.get(i)).setScore(lines.size() - i);
        }
        board.lines = lines;
    }

    private static String fill(String line, Player player) {
        return line.replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{kills}", String.valueOf(player.getStatistic(Statistic.PLAYER_KILLS)))
                .replace("{deaths}", String.valueOf(player.getStatistic(Statistic.DEATHS)))
                .replace("{hours}", String.valueOf(player.getStatistic(Statistic.PLAY_ONE_MINUTE) / TICKS_PER_HOUR))
                .replace("{x}", String.valueOf(player.getLocation().getBlockX()))
                .replace("{y}", String.valueOf(player.getLocation().getBlockY()))
                .replace("{z}", String.valueOf(player.getLocation().getBlockZ()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a sidebar.");
            return true;
        }
        if (isHidden(player)) {
            player.getPersistentDataContainer().remove(hiddenKey);
            showIfWanted(player);
        } else {
            player.getPersistentDataContainer().set(hiddenKey, PersistentDataType.BYTE, (byte) 1);
            hide(player);
        }
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        showIfWanted(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        boards.remove(event.getPlayer().getUniqueId());
    }
}
