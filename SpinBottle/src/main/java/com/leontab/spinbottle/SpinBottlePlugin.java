package com.leontab.spinbottle;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class SpinBottlePlugin extends JavaPlugin {

    private static final int[] PAUSES = {2, 2, 2, 3, 3, 4, 5, 6, 8, 10, 13, 17};

    private final Set<UUID> spinning = new HashSet<>();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can spin the bottle.");
            return true;
        }
        List<Player> players = new ArrayList<>();
        for (Player other : player.getWorld().getPlayers()) {
            if (player.canSee(other) && other.getLocation().distanceSquared(player.getLocation()) <= 100) {
                players.add(other);
            }
        }
        if (players.size() < 3) {
            player.sendMessage(ChatColor.RED + "At least two others have to be near you.");
        } else if (spinning.add(player.getUniqueId())) {
            Collections.shuffle(players);
            spin(player, players, 0);
        }
        return true;
    }

    private void spin(Player owner, List<Player> players, int step) {
        Player now = players.get(step % players.size());
        if (step == PAUSES.length) {
            spinning.remove(owner.getUniqueId());
            players.forEach(player -> {
                player.sendMessage(ChatColor.GOLD + "The bottle points at " + now.getName() + "!");
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1, 1);
            });
            return;
        }
        players.forEach(player -> {
            player.sendTitle(" ", ChatColor.YELLOW + now.getName(), 0, 30, 5);
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.5f);
        });
        getServer().getScheduler().runTaskLater(this, () -> spin(owner, players, step + 1), PAUSES[step]);
    }
}
