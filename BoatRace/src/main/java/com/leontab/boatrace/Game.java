package com.leontab.boatrace;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Boat;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

class Game extends Match {

    static final int WIDTH = 15;

    private Location corner;
    private int length;
    private final Map<UUID, Boat> boats = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Boat Race", "boatrace", 2);
    }

    /** Where the gap in a wall begins. Two gaps in a row are never at the same side. */
    static List<Integer> gaps(int walls, Random random) {
        List<Integer> gaps = new ArrayList<>();
        int last = -10;
        for (int i = 0; i < walls; i++) {
            int gap = random.nextInt(WIDTH - 4);
            while (Math.abs(gap - last) < 4) {
                gap = random.nextInt(WIDTH - 4);
            }
            gaps.add(gap);
            last = gap;
        }
        return gaps;
    }

    @Override
    void prepare() {
        boats.clear();
        corner = sky().add(-WIDTH / 2, 0, 0);
        length = Math.max(30, Math.min(200, plugin.getConfig().getInt("length", 120)));
        floor = corner.getY() - 5;
        change(corner.clone().add(0, 0, -4), WIDTH, 1, length + 12, Material.PACKED_ICE);
        change(corner.clone().add(0, 0, length), WIDTH, 1, 1, Material.GOLD_BLOCK);
        for (int side = 0; side < 2; side++) {
            change(corner.clone().add(side * (WIDTH + 1) - 1, 1, -5), 1, 2, length + 14, Material.BLUE_STAINED_GLASS);
            change(corner.clone().add(0, 1, side * (length + 13) - 5), WIDTH, 2, 1, Material.BLUE_STAINED_GLASS);
        }
        int z = 15;
        for (int gap : gaps((length - 10) / 15, new Random())) {
            for (int x = 0; x < WIDTH; x++) {
                if (x < gap || x > gap + 3) {
                    change(corner.clone().add(x, 1, z).getBlock(), Material.SNOW_BLOCK);
                }
            }
            z += 15;
        }
    }

    @Override
    Location spawnOf(Player player) {
        int number = numberOf(player);
        return corner.clone().add(1.5 + number * 3 % (WIDTH - 2), 1, -2 + number * 3 / (WIDTH - 2) * 3);
    }

    @Override
    void equip(Player player) {
        mount(player, spawnOf(player));
        player.sendMessage(ChatColor.AQUA + "Go! The finish line is gold.");
    }

    /** Since 1.21.3 every wood has a type of its own. */
    private static EntityType boatType() {
        EntityType oak = EntityType.fromName("oak_boat");
        return oak != null ? oak : EntityType.valueOf("BOAT");
    }

    private void mount(Player player, Location place) {
        Boat boat = boats.get(player.getUniqueId());
        if (boat == null || !boat.isValid()) {
            boat = keep((Boat) place.getWorld().spawnEntity(place, boatType()));
            boat.setInvulnerable(true);
            boats.put(player.getUniqueId(), boat);
        }
        boat.addPassenger(player);
    }

    @Override
    void fell(Player player) {
        // A new boat, because the old one is still falling
        Boat boat = boats.remove(player.getUniqueId());
        if (boat != null) {
            boat.remove();
        }
        super.fell(player);
        mount(player, spawnOf(player));
    }

    @Override
    void tick() {
        for (Player player : List.copyOf(points.keySet())) {
            if (!(player.getVehicle() instanceof Boat)) {
                Boat boat = boats.get(player.getUniqueId());
                Location place = boat != null && boat.isValid() ? boat.getLocation() : spawnOf(player);
                player.teleport(place);
                mount(player, place);
            }
        }
    }

    @EventHandler
    public void onDrive(VehicleMoveEvent event) {
        if (event.getVehicle().getPassengers().isEmpty()
                || !(event.getVehicle().getPassengers().get(0) instanceof Player player) || !points.containsKey(player)
                || !event.getVehicle().equals(boats.get(player.getUniqueId()))) {
            return;
        }
        int way = (int) Math.max(0, event.getTo().getZ() - corner.getZ());
        points.merge(player, way, Math::max);
        if (way > length) {
            finish(List.of(player));
        }
    }
}
