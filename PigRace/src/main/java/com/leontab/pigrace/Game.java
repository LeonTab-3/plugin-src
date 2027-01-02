package com.leontab.pigrace;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private Location start;
    private int length;
    private final Map<UUID, Pig> pigs = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Pig Race", "pigrace", 2);
    }

    @Override
    void prepare() {
        start = sky();
        length = Math.max(10, Math.min(150, plugin.getConfig().getInt("length", 50)));
        floor = start.getY() - 5;
        pigs.clear();
        int lanes = points.size();
        change(start.clone().add(-1, 0, -3), lanes * 4 + 1, 1, length + 8, Material.GRASS_BLOCK);
        change(start.clone().add(-1, 0, length), lanes * 4 + 1, 1, 1, Material.GOLD_BLOCK);
        for (int lane = 0; lane <= lanes; lane++) {
            change(start.clone().add(lane * 4 - 1, 1, -3), 1, 1, length + 8, Material.OAK_FENCE);
        }
        change(start.clone().add(-1, 1, -4), lanes * 4 + 1, 2, 1, Material.OAK_FENCE);
        change(start.clone().add(-1, 1, length + 5), lanes * 4 + 1, 2, 1, Material.OAK_FENCE);
    }

    @Override
    Location spawnOf(Player player) {
        return start.clone().add(numberOf(player) * 4 + 1.5, 1, -1);
    }

    @Override
    void equip(Player player) {
        ItemStack rod = new ItemStack(Material.CARROT_ON_A_STICK);
        ItemMeta meta = rod.getItemMeta();
        meta.setUnbreakable(true);
        rod.setItemMeta(meta);
        player.getInventory().setItem(0, rod);
        player.getInventory().setHeldItemSlot(0);
        mount(player);
    }

    @Override
    void fell(Player player) {
        // A new pig waits at the start, because the old one is still falling
        Pig pig = pigs.remove(player.getUniqueId());
        if (pig != null) {
            pig.remove();
        }
        super.fell(player);
        mount(player);
    }

    private void mount(Player player) {
        Pig pig = pigs.get(player.getUniqueId());
        if (pig == null || !pig.isValid()) {
            pig = keep(player.getWorld().spawn(player.getLocation(), Pig.class));
            pig.setSaddle(true);
            pig.setInvulnerable(true);
            pigs.put(player.getUniqueId(), pig);
        }
        pig.addPassenger(player);
    }

    @Override
    void tick() {
        for (Player player : List.copyOf(points.keySet())) {
            double way = player.getLocation().getZ() - start.getZ();
            points.merge(player, (int) Math.max(0, way), Math::max);
            if (way > length && player.getVehicle() instanceof Pig) {
                finish(List.of(player));
                return;
            }
            // Walking is no racing
            if (player.getVehicle() == null) {
                Pig pig = pigs.get(player.getUniqueId());
                if (pig != null && pig.isValid()) {
                    player.teleport(pig.getLocation());
                }
                mount(player);
            }
        }
    }
}
