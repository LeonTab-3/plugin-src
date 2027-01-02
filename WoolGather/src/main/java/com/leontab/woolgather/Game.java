package com.leontab.woolgather;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private final Set<Sheep> flock = new HashSet<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Wool Gather", "woolgather", 2);
    }

    static int valueOf(DyeColor color) {
        return switch (color == null ? DyeColor.WHITE : color) {
            case WHITE -> 1;
            case BLACK, GRAY, LIGHT_GRAY, BROWN -> 2;
            case PINK -> 5;
            default -> 3;
        };
    }

    @Override
    void prepare() {
        flock.clear();
    }

    @Override
    void equip(Player player) {
        ItemStack shears = new ItemStack(Material.SHEARS);
        ItemMeta meta = shears.getItemMeta();
        meta.setUnbreakable(true);
        shears.setItemMeta(meta);
        player.getInventory().setItem(0, shears);
        player.getInventory().setHeldItemSlot(0);
    }

    @Override
    boolean allowsItems() {
        // Otherwise nobody could click a sheep
        return true;
    }

    @Override
    void tick() {
        flock.removeIf(sheep -> !sheep.isValid());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int radius = Math.max(3, Math.min(50, plugin.getConfig().getInt("radius", 14)));
        int wanted = Math.max(1, Math.min(100, plugin.getConfig().getInt("sheep", 20)));
        for (int i = 0; i < 4 && flock.size() < wanted; i++) {
            Location place = middle.clone().add(random.nextInt(-radius, radius + 1), 1,
                    random.nextInt(-radius, radius + 1));
            if (!place.getBlock().getType().isSolid()) {
                DyeColor[] colors = DyeColor.values();
                spawn(place, random.nextInt(3) > 0 ? DyeColor.WHITE : colors[random.nextInt(colors.length)]);
            }
        }
    }

    Sheep spawn(Location place, DyeColor color) {
        Sheep sheep = keep(place.getWorld().spawn(place, Sheep.class));
        sheep.setColor(color);
        flock.add(sheep);
        return sheep;
    }

    /** Hungry sheep would turn the grass of the world into dirt. */
    @EventHandler(ignoreCancelled = true)
    public void onEat(EntityChangeBlockEvent event) {
        if (event.getEntity() instanceof Sheep sheep && flock.contains(sheep)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        if (event.getEntity() instanceof Sheep sheep && flock.contains(sheep)) {
            event.setCancelled(true);
            if (points.containsKey(event.getPlayer())) {
                flock.remove(sheep);
                sheep.remove();
                int value = valueOf(sheep.getColor());
                points.merge(event.getPlayer(), value, Integer::sum);
                event.getPlayer().sendMessage(ChatColor.GREEN + "+" + value + " (" + points.get(event.getPlayer())
                        + ")");
            }
        }
    }
}
