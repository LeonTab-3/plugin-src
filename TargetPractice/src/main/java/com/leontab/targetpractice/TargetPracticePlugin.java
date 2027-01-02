package com.leontab.targetpractice;

import io.papermc.paper.event.block.TargetHitEvent;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TargetPracticePlugin extends JavaPlugin implements Listener {

    static final int ARROWS = 10;

    private record Series(int hits, int points) {
    }

    private final Map<UUID, Series> running = new HashMap<>();
    private Record record;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        record = new Record(this, false);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            player.sendMessage(ChatColor.GOLD + "Your record: " + record.get(player) + " of " + ARROWS * 15);
        } else {
            sender.sendMessage("Only players have a record.");
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(TargetHitEvent event) {
        Block target = event.getHitBlock();
        if (target == null || !(event.getEntity().getShooter() instanceof Player player)) {
            return;
        }
        int distance = getConfig().getInt("distance", 10);
        if (!player.getWorld().equals(target.getWorld())
                || player.getLocation().distance(target.getLocation().add(0.5, 0.5, 0.5)) < distance) {
            player.sendMessage(ChatColor.RED + "Stand at least " + distance + " blocks away.");
            return;
        }
        add(player, event.getSignalStrength());
    }

    void add(Player player, int points) {
        Series before = running.getOrDefault(player.getUniqueId(), new Series(0, 0));
        Series now = new Series(before.hits + 1, before.points + points);
        player.sendMessage(ChatColor.YELLOW + "" + points + " points! " + ChatColor.GRAY + "(" + now.hits + " of "
                + ARROWS + ")");
        player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1, 0.5f + points / 15f);
        if (now.hits < ARROWS) {
            running.put(player.getUniqueId(), now);
            return;
        }
        running.remove(player.getUniqueId());
        player.sendMessage(ChatColor.GREEN + "You have " + now.points + " of " + ARROWS * 15 + " points.");
        record.add(player, now.points);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        running.remove(event.getPlayer().getUniqueId());
    }
}
