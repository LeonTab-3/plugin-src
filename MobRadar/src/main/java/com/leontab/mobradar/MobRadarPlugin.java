package com.leontab.mobradar;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class MobRadarPlugin extends JavaPlugin {

    private SpecialItem radar;
    private double range;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        range = Math.max(5, Math.min(100, getConfig().getDouble("range", 40)));
        radar = new SpecialItem(this, "mobradar", Material.CLOCK, "Mob radar", "Finds monsters around you")
                .craftedFrom(1, "RBR", "BCB", "RBR", Map.of('R', Material.REDSTONE, 'B', Material.BONE, 'C',
                        Material.CLOCK));
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::show), 20, 20);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return radar.give(sender, args);
    }

    String scan(Player player) {
        Location place = player.getLocation();
        List<Entity> monsters = player.getNearbyEntities(range, range, range).stream()
                .filter(Monster.class::isInstance)
                .sorted(Comparator.comparingDouble(monster -> monster.getLocation().distanceSquared(place))).toList();
        if (monsters.isEmpty()) {
            return ChatColor.GREEN + "No monsters within " + Math.round(range) + " blocks";
        }
        Entity closest = monsters.get(0);
        double height = closest.getLocation().getY() - place.getY();
        return ChatColor.RED + "" + monsters.size() + " monsters, closest: "
                + closest.getType().getKey().getKey().replace('_', ' ') + ", "
                + Math.round(closest.getLocation().distance(place)) + " blocks"
                + (height > 4 ? " above you" : height < -4 ? " below you" : "");
    }

    private void show(Player player) {
        if (radar.is(player.getInventory().getItemInMainHand())) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(scan(player)));
        }
    }
}
