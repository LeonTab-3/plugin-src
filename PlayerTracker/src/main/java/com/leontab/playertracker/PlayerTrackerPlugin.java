package com.leontab.playertracker;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;
import java.util.Map;

public class PlayerTrackerPlugin extends JavaPlugin {

    private SpecialItem tracker;
    private double range;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        range = Math.max(10, getConfig().getDouble("range", 1000));
        tracker = new SpecialItem(this, "tracker", Material.RECOVERY_COMPASS, "Player tracker",
                "Shows the closest player", "Sneaking players are hidden").craftedFrom(1, " E ", "ECE", " E ",
                Map.of('E', Material.ENDER_EYE, 'C', Material.COMPASS));
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::show), 10, 10);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return tracker.give(sender, args);
    }

    Player findClosest(Player player) {
        return player.getWorld().getPlayers().stream()
                .filter(other -> !other.equals(player) && !other.isSneaking() && player.canSee(other)
                        && other.getGameMode() != GameMode.SPECTATOR
                        && other.getLocation().distanceSquared(player.getLocation()) <= range * range)
                .min(Comparator.comparingDouble(other -> other.getLocation().distanceSquared(player.getLocation())))
                .orElse(null);
    }

    /** Returns an arrow as seen by the player. */
    static String arrowTo(Location from, Location to) {
        double wanted = Math.toDegrees(Math.atan2(from.getX() - to.getX(), to.getZ() - from.getZ()));
        int step = (int) Math.floorMod(Math.round((wanted - from.getYaw()) / 45), 8L);
        return "↑↗→↘↓↙←↖".substring(step, step + 1);
    }

    private void show(Player player) {
        if (!tracker.is(player.getInventory().getItemInMainHand())) {
            return;
        }
        Player found = findClosest(player);
        String text = found == null ? ChatColor.GRAY + "Nobody is near."
                : ChatColor.AQUA + arrowTo(player.getLocation(), found.getLocation()) + " " + found.getName() + ", "
                        + Math.round(found.getLocation().distance(player.getLocation())) + " blocks";
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(text));
    }
}
