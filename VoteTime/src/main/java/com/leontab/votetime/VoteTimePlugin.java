package com.leontab.votetime;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class VoteTimePlugin extends JavaPlugin {

    private static final long NIGHT_START = 12_500;
    private static final long NIGHT_END = 23_500;
    private static final long DAY_LENGTH = 24_000;

    /** What is being voted on, and in which world. */
    private record Topic(UUID world, boolean day) {
    }

    private static class Vote {
        private final long endMillis;
        private final Set<UUID> voters = new HashSet<>();

        Vote(long endMillis) {
            this.endMillis = endMillis;
        }
    }

    private final Map<Topic, Vote> votes = new HashMap<>();
    private int neededPercent;
    private int voteSeconds;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        neededPercent = Math.max(1, Math.min(100, getConfig().getInt("needed-percent", 50)));
        voteSeconds = Math.max(5, getConfig().getInt("vote-seconds", 60));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can vote.");
            return true;
        }
        World world = player.getWorld();
        boolean day = command.getName().equals("voteday");
        if (world.getEnvironment() != World.Environment.NORMAL) {
            player.sendMessage(ChatColor.RED + "There is no day and no weather here.");
        } else if (day && !isNight(world)) {
            player.sendMessage(ChatColor.RED + "It already is day.");
        } else if (!day && !world.hasStorm()) {
            player.sendMessage(ChatColor.RED + "The weather already is good.");
        } else {
            vote(player, new Topic(world.getUID(), day));
        }
        return true;
    }

    private static boolean isNight(World world) {
        return world.getTime() >= NIGHT_START && world.getTime() < NIGHT_END;
    }

    private void vote(Player player, Topic topic) {
        World world = player.getWorld();
        Vote vote = votes.get(topic);
        if (vote == null || clock.millis() > vote.endMillis) {
            vote = new Vote(clock.millis() + voteSeconds * 1000L);
            votes.put(topic, vote);
        }
        if (!vote.voters.add(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You have already voted.");
            return;
        }
        // Only players who are still in this world count
        List<Player> players = world.getPlayers();
        Set<UUID> voters = vote.voters;
        long count = players.stream().filter(other -> voters.contains(other.getUniqueId())).count();
        int needed = Math.max(1, (int) Math.ceil(players.size() * neededPercent / 100.0));
        String goal = topic.day() ? "day" : "good weather";
        tell(players, ChatColor.YELLOW + player.getName() + " votes for " + goal + " (" + count + " of " + needed
                + "). Vote with " + (topic.day() ? "/voteday" : "/votesun") + ".");
        if (count < needed) {
            return;
        }
        votes.remove(topic);
        if (topic.day()) {
            // Goes forward to the next morning. Going back would confuse other plugins and the moon.
            world.setFullTime((world.getFullTime() / DAY_LENGTH + 1) * DAY_LENGTH);
        } else {
            world.setStorm(false);
            world.setThundering(false);
        }
        tell(players, ChatColor.GREEN + "The players have chosen " + goal + "!");
    }

    private static void tell(List<Player> players, String message) {
        players.forEach(player -> player.sendMessage(message));
    }
}
