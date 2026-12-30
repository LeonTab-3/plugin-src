package com.leontab.jobboard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class JobBoardPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "jobs.<number>.owner|name|text|prize|worker|workername" and "ready.<uuid>": diamonds

    @Override
    public void onEnable() {
        data = new DataFile(this, "jobs.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use the job board.");
            return true;
        }
        if (args.length == 0) {
            show(player);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("offer") && args.length > 2 && args[1].matches("[1-9][0-9]{0,3}")) {
            offer(player, Integer.parseInt(args[1]), String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
            return true;
        }
        if (args.length != 2 || !List.of("take", "leave", "pay", "cancel").contains(action)) {
            return false;
        }
        ConfigurationSection job = args[1].matches("[0-9]{1,9}")
                ? data.yaml.getConfigurationSection("jobs." + args[1]) : null;
        if (job == null) {
            player.sendMessage(ChatColor.RED + "There is no job with this number.");
            return true;
        }
        String id = player.getUniqueId().toString();
        boolean isOwner = id.equals(job.getString("owner"));
        String worker = job.getString("worker");
        switch (action) {
            case "take" -> {
                if (isOwner || worker != null) {
                    player.sendMessage(ChatColor.RED + "You cannot take this job.");
                    return true;
                }
                job.set("worker", id);
                job.set("workername", player.getName());
                player.sendMessage(ChatColor.GREEN + "Good luck! " + job.getString("name") + " pays you afterwards.");
                tell(job.getString("owner"), player.getName() + " takes your job: " + job.getString("text"));
            }
            case "leave" -> {
                if (!id.equals(worker)) {
                    player.sendMessage(ChatColor.RED + "This is not your job.");
                    return true;
                }
                job.set("worker", null);
                job.set("workername", null);
                player.sendMessage(ChatColor.YELLOW + "Somebody else can take the job now.");
            }
            default -> {
                if (!isOwner || action.equals("pay") == (worker == null)) {
                    player.sendMessage(ChatColor.RED + (!isOwner ? "This is not your job."
                            : worker == null ? "Nobody works on it." : "Somebody is working on it."));
                    return true;
                }
                data.yaml.set("jobs." + args[1], null);
                String winner = worker == null ? id : worker;
                data.yaml.set("ready." + winner, data.yaml.getInt("ready." + winner) + job.getInt("prize"));
                player.sendMessage(ChatColor.GREEN + (worker == null ? "The job is gone." : "You paid the worker."));
                Player online = Bukkit.getPlayer(UUID.fromString(winner));
                if (online != null) {
                    payOut(online);
                }
            }
        }
        data.save();
        return true;
    }

    private void tell(String id, String text) {
        Player player = Bukkit.getPlayer(UUID.fromString(id));
        if (player != null) {
            player.sendMessage(ChatColor.GOLD + text);
        }
    }

    private void show(Player player) {
        ConfigurationSection jobs = data.yaml.getConfigurationSection("jobs");
        boolean isEmpty = jobs == null || jobs.getKeys(false).isEmpty();
        player.sendMessage(ChatColor.GOLD + (isEmpty ? "There are no jobs. Offer one!" : "Jobs:"));
        for (String number : isEmpty ? Set.<String>of() : jobs.getKeys(false)) {
            String worker = jobs.getString(number + ".workername");
            player.sendMessage(ChatColor.YELLOW + "#" + number + " " + jobs.getString(number + ".name") + ": "
                    + ChatColor.WHITE + jobs.getString(number + ".text") + ChatColor.AQUA + " ("
                    + jobs.getInt(number + ".prize") + " diamonds)"
                    + (worker == null ? "" : ChatColor.GRAY + " taken by " + worker));
        }
    }

    private void offer(Player player, int prize, String text) {
        if (Diamonds.take(player, prize)) {
            int number = data.yaml.getInt("next", 1);
            data.yaml.set("next", number + 1);
            data.yaml.set("jobs." + number + ".owner", player.getUniqueId().toString());
            data.yaml.set("jobs." + number + ".name", player.getName());
            data.yaml.set("jobs." + number + ".text", text);
            data.yaml.set("jobs." + number + ".prize", prize);
            data.save();
            getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " offers a job for " + prize
                    + " diamonds: " + ChatColor.WHITE + text + ChatColor.GOLD + " /jobboard take " + number);
        }
    }

    private void payOut(Player player) {
        String path = "ready." + player.getUniqueId();
        int diamonds = data.yaml.getInt(path);
        if (diamonds > 0) {
            data.yaml.set(path, null);
            data.save();
            Diamonds.give(player, diamonds);
            player.sendMessage(ChatColor.GREEN + "You got " + diamonds + " diamonds from the job board.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        payOut(event.getPlayer());
    }
}
