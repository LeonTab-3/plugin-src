package com.leontab.sheepwars;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final int DISTANCE = 28;

    private Location start;
    private final Map<Sheep, Integer> flying = new HashMap<>(); // Ticks in the air
    private BukkitTask task;

    Game(JavaPlugin plugin) {
        super(plugin, "Sheep Wars", "sheepwars", 2);
    }

    @Override
    void prepare() {
        start = sky();
        floor = start.getY() - 8;
        flying.clear();
        for (int island = 0; island < points.size(); island++) {
            Location middle = middle(island);
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    if (x * x + z * z <= 27) {
                        change(middle.getBlock().getRelative(x, -1, z), Material.GRASS_BLOCK);
                        change(middle.getBlock().getRelative(x, -2, z), Material.DIRT);
                    }
                }
            }
        }
        if (task != null) {
            task.cancel();
        }
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::fly, 2, 2);
    }

    /** The islands stand in a circle, so everybody can reach everybody. */
    private Location middle(int island) {
        int count = Math.max(2, points.size());
        double angle = Math.PI * 2 * island / count;
        double radius = count == 2 ? DISTANCE / 2.0 : DISTANCE / 2.0 / Math.sin(Math.PI / count);
        return start.clone().add(Math.round(Math.cos(angle) * radius), 0, Math.round(Math.sin(angle) * radius));
    }

    private final Map<UUID, Integer> islands = new HashMap<>();

    @Override
    Location spawnOf(Player player) {
        int island = islands.computeIfAbsent(player.getUniqueId(), id -> List.copyOf(points.keySet()).indexOf(player));
        Location place = middle(Math.max(0, island)).add(0.5, 0, 0.5);
        place.setDirection(start.clone().add(0.5, 0, 0.5).toVector().subtract(place.toVector()));
        return place;
    }

    @Override
    void equip(Player player) {
        player.getInventory().addItem(new ItemStack(Material.SHEEP_SPAWN_EGG, 2));
        player.sendMessage(ChatColor.YELLOW + "Right-click with a sheep to shoot it!");
    }

    @Override
    void tick() {
        if (seconds % Math.max(1, plugin.getConfig().getInt("seconds-per-sheep", 4)) == 0) {
            for (Player player : points.keySet()) {
                if (!player.getInventory().containsAtLeast(new ItemStack(Material.SHEEP_SPAWN_EGG), 5)) {
                    player.getInventory().addItem(new ItemStack(Material.SHEEP_SPAWN_EGG));
                }
            }
        }
    }

    @EventHandler
    public void onShoot(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!points.containsKey(player) || event.getItem() == null || event.getAction() == Action.PHYSICAL
                || event.getItem().getType() != Material.SHEEP_SPAWN_EGG) {
            return;
        }
        event.setCancelled(true);
        if (event.getAction().name().startsWith("RIGHT") && event.getHand() == EquipmentSlot.HAND) {
            player.getInventory().removeItem(new ItemStack(Material.SHEEP_SPAWN_EGG));
            shoot(player);
        }
    }

    Sheep shoot(Player player) {
        Sheep sheep = keep(player.getWorld().spawn(player.getEyeLocation(), Sheep.class));
        DyeColor[] colors = DyeColor.values();
        sheep.setColor(colors[ThreadLocalRandom.current().nextInt(colors.length)]);
        sheep.setInvulnerable(true);
        sheep.setVelocity(player.getEyeLocation().getDirection().multiply(1.7));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SHEEP_AMBIENT, 2, 1.4f);
        flying.put(sheep, 0);
        return sheep;
    }

    private void fly() {
        if (!isRunning()) {
            task.cancel();
            flying.clear();
            return;
        }
        for (Sheep sheep : List.copyOf(flying.keySet())) {
            int ticks = flying.merge(sheep, 2, Integer::sum);
            Location place = sheep.getLocation();
            if (!sheep.isValid() || place.getY() < floor) {
                flying.remove(sheep);
                sheep.remove();
            } else if (ticks > 6 && place.clone().subtract(0, 0.3, 0).getBlock().getType().isSolid() || ticks > 160) {
                flying.remove(sheep);
                sheep.remove();
                explode(place);
            }
        }
    }

    void explode(Location place) {
        double radius = Math.max(1, Math.min(6, plugin.getConfig().getDouble("radius", 2.5)));
        int around = (int) Math.ceil(radius);
        for (int x = -around; x <= around; x++) {
            for (int y = -around; y <= around; y++) {
                for (int z = -around; z <= around; z++) {
                    Block block = place.getBlock().getRelative(x, y, z);
                    boolean isIsland = block.getType() == Material.GRASS_BLOCK || block.getType() == Material.DIRT;
                    if (isIsland && x * x + y * y + z * z <= radius * radius && block.getY() >= floor) {
                        change(block, Material.AIR);
                    }
                }
            }
        }
        place.getWorld().playSound(place, Sound.ENTITY_GENERIC_EXPLODE, 2, 1.2f);
        for (Player player : points.keySet()) {
            Vector way = player.getLocation().toVector().subtract(place.toVector());
            if (way.length() < radius + 2 && way.lengthSquared() > 0) {
                player.setVelocity(way.normalize().multiply(0.7).setY(0.5));
            }
        }
    }

    @Override
    void fell(Player player) {
        out(player, player.getName() + " fell down.");
    }

    @Override
    void end() {
        super.end();
        islands.clear();
    }
}
