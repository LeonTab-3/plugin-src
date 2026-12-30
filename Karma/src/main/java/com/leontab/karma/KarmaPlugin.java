package com.leontab.karma;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.Comparator;

public class KarmaPlugin extends JavaPlugin {

    private DataFile data; // "<uuid>.name|points|day|last"

    @Override
    public void onEnable() {
        data = new DataFile(this, "karma.yml");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("karma")) {
            if (sender instanceof Player player) {
                player.sendMessage(ChatColor.GREEN + "You have "
                        + data.yaml.getInt(player.getUniqueId() + ".points") + " points.");
            }
            data.yaml.getKeys(false).stream().filter(id -> data.yaml.getInt(id + ".points") > 0)
                    .sorted(Comparator.comparingInt(id -> -data.yaml.getInt(id + ".points"))).limit(5)
                    .forEach(id -> sender.sendMessage(ChatColor.YELLOW + data.yaml.getString(id + ".name") + ": "
                            + ChatColor.WHITE + data.yaml.getInt(id + ".points")));
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can thank.");
            return true;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        if (other == null || other.equals(player)) {
            player.sendMessage(ChatColor.RED + "This player is not online.");
        } else {
            thank(player, other, LocalDate.now().toEpochDay());
        }
        return true;
    }

    void thank(Player player, Player other, long today) {
        String own = player.getUniqueId().toString();
        String id = other.getUniqueId().toString();
        if (data.yaml.getLong(own + ".day") == today) {
            player.sendMessage(ChatColor.RED + "You already thanked somebody today.");
        } else if (id.equals(data.yaml.getString(own + ".last"))) {
            player.sendMessage(ChatColor.RED + "You thanked this player the last time. Is there nobody else?");
        } else {
            data.yaml.set(own + ".day", today);
            data.yaml.set(own + ".last", id);
            data.yaml.set(id + ".name", other.getName());
            data.yaml.set(id + ".points", data.yaml.getInt(id + ".points") + 1);
            data.save();
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + player.getName() + " thanks " + other.getName() + "!");
        }
    }
}
