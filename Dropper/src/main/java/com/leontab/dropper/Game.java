package com.leontab.dropper;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

class Game extends Match {

    static final int WIDTH = 9;

    private final Map<UUID, Integer> levels = new HashMap<>();
    private Location start;
    private int height;

    Game(JavaPlugin plugin) {
        super(plugin, "Dropper", "dropper", 2);
    }

    /** Returns the fields that are blocked. At least a third of them stays free. */
    static Set<Integer> obstacle(Random random) {
        Set<Integer> blocked = new HashSet<>();
        int kind = random.nextInt(3);
        int offset = random.nextInt(WIDTH);
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < WIDTH; z++) {
                boolean isBlocked = switch (kind) {
                    case 0 -> (x + offset) % 3 != 0; // Stripes
                    case 1 -> (offset % 2 == 0) == (x < WIDTH / 2) || (offset % 3 == 0) == (z < WIDTH / 2); // Corner
                    default -> Math.max(Math.abs(x - WIDTH / 2), Math.abs(z - WIDTH / 2)) <= 2; // Middle
                };
                if (isBlocked) {
                    blocked.add(z * WIDTH + x);
                }
            }
        }
        return blocked;
    }

    private int levels() {
        return Math.max(1, Math.min(5, plugin.getConfig().getInt("levels", 3)));
    }

    @Override
    void prepare() {
        levels.clear();
        start = sky().add(0, 20, 0);
        height = Math.max(20, Math.min(100, plugin.getConfig().getInt("height", 60)));
        // Never below the world, and never through the ground
        height = (int) Math.min(height, start.getY() - middle.getY() - 5);
        for (int level = 0; level < levels(); level++) {
            build(start.clone().add(level * (WIDTH + 4), 0, 0), new Random());
        }
    }

    private void build(Location top, Random random) {
        Location bottom = top.clone().subtract(0, height, 0);
        change(bottom.clone().add(-1, -1, -1), WIDTH + 2, 1, WIDTH + 2, Material.LAPIS_BLOCK);
        change(bottom, WIDTH, 2, WIDTH, Material.WATER);
        for (int side = 0; side < 2; side++) {
            change(bottom.clone().add(side * (WIDTH + 1) - 1, 0, -1), 1, height + 4, WIDTH + 2,
                    Material.BLUE_STAINED_GLASS);
            change(bottom.clone().add(-1, 0, side * (WIDTH + 1) - 1), WIDTH + 2, height + 4, 1,
                    Material.BLUE_STAINED_GLASS);
        }
        int distance = Math.max(5, plugin.getConfig().getInt("distance", 9));
        for (int y = distance; y < height - 8; y += distance) {
            for (int field : obstacle(random)) {
                change(bottom.clone().add(field % WIDTH, y, field / WIDTH).getBlock(), Material.ORANGE_CONCRETE);
            }
        }
        // A small board to begin on
        change(top.clone().add(0, 0, 0), WIDTH, 1, 2, Material.OAK_PLANKS);
    }

    @Override
    Location spawnOf(Player player) {
        int level = levels.getOrDefault(player.getUniqueId(), 0);
        return start.clone().add(level * (WIDTH + 4) + WIDTH / 2.0, 1, 0.8);
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.AQUA + "Jump down and reach the water!");
    }

    @EventHandler
    public void onFall(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!points.containsKey(player) || event.getTo() == null || event.getTo().getY() > start.getY() - 2) {
            return;
        }
        Location feet = event.getTo();
        if (feet.getBlock().getType() == Material.WATER) {
            // Moving somebody inside of this event would be undone
            plugin.getServer().getScheduler().runTask(plugin, () -> landed(player));
        } else if (feet.clone().subtract(0, 0.2, 0).getBlock().getType() == Material.ORANGE_CONCRETE) {
            plugin.getServer().getScheduler().runTask(plugin, () -> fell(player));
        }
    }

    void landed(Player player) {
        if (!points.containsKey(player) || player.getLocation().getY() > start.getY() - 2) {
            return;
        }
        int level = levels.merge(player.getUniqueId(), 1, Integer::sum);
        points.put(player, level);
        if (level >= levels()) {
            finish(List.of(player));
        } else {
            say(ChatColor.GREEN + player.getName() + " finished level " + level + ".");
            super.fell(player);
        }
    }
}
