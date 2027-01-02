package com.leontab.lightcycles;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private static final List<Material> COLORS = List.of(Material.RED_STAINED_GLASS, Material.BLUE_STAINED_GLASS,
            Material.LIME_STAINED_GLASS, Material.YELLOW_STAINED_GLASS, Material.PINK_STAINED_GLASS,
            Material.CYAN_STAINED_GLASS, Material.ORANGE_STAINED_GLASS, Material.PURPLE_STAINED_GLASS);

    private Location start;
    private int players; // At the start, so the places stay the same when somebody leaves
    private int size;
    private final Map<UUID, Deque<Block>> ways = new HashMap<>();
    private final Map<UUID, Integer> still = new HashMap<>();
    private final Map<UUID, Material> colors = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Light Cycles", "lightcycles", 2);
    }

    @Override
    void prepare() {
        players = points.size();
        size = Math.max(21, Math.min(81, plugin.getConfig().getInt("size", 41)));
        start = sky().add(-size / 2, 0, -size / 2);
        floor = start.getY() - 5;
        ways.clear();
        still.clear();
        colors.clear();
        change(start, size, 1, size, Material.BLACK_CONCRETE);
        for (int side = 0; side < 2; side++) {
            change(start.clone().add(side * (size - 1), 1, 0), 1, 4, size, Material.LIGHT_BLUE_STAINED_GLASS);
            change(start.clone().add(0, 1, side * (size - 1)), size, 4, 1, Material.LIGHT_BLUE_STAINED_GLASS);
        }
    }

    @Override
    Location spawnOf(Player player) {
        int number = numberOf(player);
        double angle = Math.PI * 2 * number / Math.max(1, players);
        double radius = size / 2.0 - 5;
        Location place = start.clone().add(size / 2.0 + Math.cos(angle) * radius, 1, size / 2.0
                + Math.sin(angle) * radius);
        place.setDirection(new Vector(-Math.cos(angle), 0, -Math.sin(angle)));
        return place;
    }

    @Override
    void equip(Player player) {
        colors.put(player.getUniqueId(), COLORS.get(colors.size() % COLORS.size()));
        ways.put(player.getUniqueId(), new ArrayDeque<>());
        still.put(player.getUniqueId(), -3); // Some time to begin
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 3600, 1, true, false));
        player.sendMessage(ChatColor.AQUA + "Run! Your wall follows you.");
    }

    @EventHandler
    public void onRun(PlayerMoveEvent event) {
        if (event.getTo() != null && points.containsKey(event.getPlayer())) {
            step(event.getPlayer(), event.getTo().getBlock());
        }
    }

    void step(Player player, Block now) {
        Deque<Block> way = ways.get(player.getUniqueId());
        Block ground = now.getWorld().getBlockAt(now.getX(), start.getBlockY() + 1, now.getZ());
        if (way == null || ground.equals(way.peekLast())) {
            return;
        }
        way.addLast(ground);
        still.merge(player.getUniqueId(), 0, (before, zero) -> Math.min(before, 0));
        points.merge(player, 1, Integer::sum);
        // The wall begins two blocks behind, or nobody could turn around
        while (way.size() > 3) {
            Block wall = way.removeFirst();
            if (!way.contains(wall) && wall.getType().isAir()) {
                for (int y = 0; y < 3; y++) {
                    change(wall.getRelative(0, y, 0), colors.get(player.getUniqueId()));
                }
            }
        }
    }

    @Override
    void tick() {
        for (Player player : List.copyOf(points.keySet())) {
            if (isRunning() && points.containsKey(player) && still.merge(player.getUniqueId(), 1, Integer::sum) > 2) {
                out(player, player.getName() + " stopped and is out.");
            }
        }
    }

    @Override
    void fell(Player player) {
        out(player, player.getName() + " fell down.");
    }
}
