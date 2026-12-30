package com.leontab.tugofwar;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private Location start;
    private double rope; // Below 0 it is at red
    private int distance;
    private ArmorStand flag;
    private final Map<UUID, Integer> teams = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Tug of War", "tugofwar", 2);
    }

    @Override
    void prepare() {
        start = sky();
        rope = 0;
        distance = Math.max(3, Math.min(20, plugin.getConfig().getInt("distance", 10)));
        teams.clear();
        int number = 0;
        for (Player player : points.keySet()) {
            teams.put(player.getUniqueId(), number++ % 2);
        }
        floor = start.getY() - 5;
        change(start.clone().add(-distance - 8, 0, -2), distance * 2 + 17, 1, 5, Material.SAND);
        change(start.clone().add(0, 0, -2), 1, 1, 5, Material.WHITE_CONCRETE);
        change(start.clone().add(-distance, 0, -2), 1, 1, 5, Material.RED_CONCRETE);
        change(start.clone().add(distance, 0, -2), 1, 1, 5, Material.BLUE_CONCRETE);
        flag = keep(start.getWorld().spawn(start.clone().add(0.5, 1, 0.5), ArmorStand.class));
        flag.setInvulnerable(true);
        flag.setGravity(false);
        flag.setCustomNameVisible(true);
        flag.setCustomName(ChatColor.GOLD + "The rope");
        flag.getEquipment().setHelmet(new ItemStack(Material.WHITE_BANNER));
    }

    int teamOf(Player player) {
        return teams.getOrDefault(player.getUniqueId(), 0);
    }

    @Override
    Location spawnOf(Player player) {
        int side = teamOf(player) == 0 ? -1 : 1;
        int row = List.copyOf(points.keySet()).indexOf(player) / 2 % 5;
        Location place = start.clone().add(side * (distance + 2 + row) + 0.5, 1, 0.5);
        place.setYaw(side < 0 ? -90 : 90);
        return place;
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.GOLD + "You are " + (teamOf(player) == 0 ? "red" : "blue")
                + ". Sneak again and again to pull!");
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (event.isSneaking() && points.containsKey(event.getPlayer())) {
            pull(event.getPlayer());
        }
    }

    void pull(Player player) {
        int team = teamOf(player);
        long size = points.keySet().stream().filter(other -> teamOf(other) == team).count();
        rope += (team == 0 ? -0.25 : 0.25) / size;
        points.merge(player, 1, Integer::sum);
        flag.teleport(start.clone().add(0.5 + rope, 1, 0.5));
        if (Math.abs(rope) >= distance) {
            win(rope < 0 ? 0 : 1);
        }
    }

    @Override
    void tick() {
        // Shows where the rope is
        int place = (int) Math.round((rope + distance) / (2 * distance) * 20);
        String bar = ChatColor.RED + "|".repeat(Math.max(0, 20 - place)) + ChatColor.BLUE + "|".repeat(Math.max(0,
                place));
        for (Player player : points.keySet()) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(bar));
        }
    }

    private void win(int team) {
        finish(points.keySet().stream().filter(player -> teamOf(player) == team).toList());
    }

    @Override
    void checkLast() {
        if (isRunning() && points.keySet().stream().mapToInt(this::teamOf).distinct().count() <= 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    @Override
    void timeUp() {
        if (Math.abs(rope) < 0.5) {
            finish(List.of());
        } else {
            win(rope < 0 ? 0 : 1);
        }
    }
}
