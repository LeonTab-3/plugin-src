package com.leontab.rockpaperscissors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Both players choose with the same command. The game ends as soon as both have chosen. */
public class RockPaperScissorsPlugin extends JavaPlugin implements Listener {

    private static final long REQUEST_MILLIS = 60_000;

    private record Move(UUID opponent, Choice choice, long expiresAt) {
    }

    private final Map<UUID, Move> moves = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can play.");
            return true;
        }
        Choice choice = args.length == 2 ? Choice.of(args[1]) : null;
        if (choice == null) {
            return false;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot play against yourself.");
        } else {
            play(player, other, choice);
        }
        return true;
    }

    private void play(Player player, Player other, Choice choice) {
        long now = System.currentTimeMillis();
        Move answer = moves.get(other.getUniqueId());
        if (answer != null && answer.opponent().equals(player.getUniqueId()) && answer.expiresAt() > now) {
            moves.remove(other.getUniqueId());
            tellResult(player, choice, other, answer.choice());
            tellResult(other, answer.choice(), player, choice);
            return;
        }
        Move old = moves.put(player.getUniqueId(), new Move(other.getUniqueId(), choice, now + REQUEST_MILLIS));
        player.sendMessage(ChatColor.GREEN + "You chose " + choice + ". Now " + other.getName() + " has to choose.");
        // Changing the choice does not need another message
        if (old == null || !old.opponent().equals(other.getUniqueId()) || old.expiresAt() <= now) {
            other.sendMessage(ChatColor.GOLD + player.getName() + " plays rock, paper, scissors with you. Choose with /rps "
                    + player.getName() + " <rock|paper|scissors>");
        }
    }

    private static void tellResult(Player player, Choice own, Player other, Choice theirs) {
        String result = own == theirs ? ChatColor.YELLOW + "Nobody won."
                : own.beats(theirs) ? ChatColor.GREEN + "You won!" : ChatColor.RED + "You lost.";
        player.sendMessage(ChatColor.GOLD + "You: " + own + ", " + other.getName() + ": " + theirs + ". " + result);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 2) {
            return null; // The names of the players
        }
        return List.of("rock", "paper", "scissors").stream()
                .filter(choice -> choice.startsWith(args[1].toLowerCase())).toList();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        moves.remove(event.getPlayer().getUniqueId());
    }
}
