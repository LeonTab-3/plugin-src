package com.leontab.votekick;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class VoteKickPlugin extends JavaPlugin implements Listener {

    private Player target;
    private String reason;
    private BukkitTask end;
    private final Map<UUID, Boolean> votes = new HashMap<>();
    private final Map<UUID, Long> begun = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isTeam(Player player) {
        return player.isOp() || player.isPermissionSet("votekick.exempt") && player.hasPermission("votekick.exempt");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Use /kick instead.");
        } else if (args.length == 1 && List.of("yes", "no").contains(args[0].toLowerCase(Locale.ROOT))) {
            vote(player, args[0].equalsIgnoreCase("yes"));
        } else if (args.length < 2) {
            return false;
        } else {
            begin(player, getServer().getPlayerExact(args[0]), String.join(" ", Arrays.copyOfRange(args, 1,
                    args.length)));
        }
        return true;
    }

    private void vote(Player player, boolean isYes) {
        if (target == null) {
            player.sendMessage(ChatColor.RED + "There is no vote.");
        } else if (player.equals(target)) {
            player.sendMessage(ChatColor.RED + "This vote is about you.");
        } else {
            votes.put(player.getUniqueId(), isYes);
            player.sendMessage(ChatColor.GREEN + "You voted " + (isYes ? "yes." : "no."));
            // Nobody has to wait when all have voted
            if (votes.size() >= getServer().getOnlinePlayers().size() - 1) {
                count();
            }
        }
    }

    private void begin(Player player, Player other, String why) {
        long pause = Math.max(0, getConfig().getLong("pause-minutes", 10)) * 60_000;
        Long last = begun.get(player.getUniqueId());
        String problem = null;
        if (target != null) {
            problem = "There already is a vote.";
        } else if (other == null || other.equals(player)) {
            problem = "This player is not here.";
        } else if (getServer().getOnlinePlayers().stream().anyMatch(this::isTeam)) {
            problem = "A team member is online. Ask them for help.";
        } else if (getServer().getOnlinePlayers().size() < Math.max(3, getConfig().getInt("min-players", 4))) {
            problem = "There are not enough players for a vote.";
        } else if (last != null && System.currentTimeMillis() - last < pause) {
            problem = "You already began a vote. Please wait.";
        }
        if (problem != null) {
            player.sendMessage(ChatColor.RED + problem);
            return;
        }
        target = other;
        reason = why;
        votes.clear();
        votes.put(player.getUniqueId(), true);
        begun.put(player.getUniqueId(), System.currentTimeMillis());
        Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " wants to kick " + other.getName() + ": " + why);
        Bukkit.broadcastMessage(ChatColor.YELLOW + "Vote with /votekick yes or /votekick no.");
        end = getServer().getScheduler().runTaskLater(this, this::count,
                Math.max(10, Math.min(600, getConfig().getInt("seconds", 45))) * 20L);
    }

    private void count() {
        long yes = votes.values().stream().filter(vote -> vote).count();
        long no = votes.size() - yes;
        Player loser = target;
        stop();
        // One or two votes are not enough
        boolean isKicked = yes >= 3 && yes * 100 >= Math.max(51, getConfig().getInt("percent", 70)) * (yes + no);
        Bukkit.broadcastMessage(ChatColor.GOLD + "The vote is over. Yes: " + yes + ", no: " + no + ".");
        if (isKicked) {
            getLogger().info(loser.getName() + " was kicked by a vote: " + reason);
            loser.kickPlayer("The players voted to kick you.\nReason: " + reason);
        }
    }

    private void stop() {
        end.cancel();
        target = null;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        votes.remove(event.getPlayer().getUniqueId());
        if (event.getPlayer().equals(target)) {
            stop();
        }
    }
}
