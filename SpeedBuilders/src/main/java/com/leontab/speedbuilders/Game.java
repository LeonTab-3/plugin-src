package com.leontab.speedbuilders;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Game extends Match {

    static final int SIZE = 5;
    private static final List<Material> BLOCKS = List.of(Material.RED_WOOL, Material.YELLOW_WOOL, Material.BLUE_WOOL,
            Material.LIME_WOOL);

    private final Map<UUID, Location> places = new HashMap<>(); // The corner of the field for the pattern
    Material[] pattern;
    private int round;
    private int left; // Seconds of this phase
    private boolean building;

    Game(JavaPlugin plugin) {
        super(plugin, "Speed Builders", "speedbuilders", 2);
    }

    @Override
    void prepare() {
        places.clear();
        round = 0;
        pattern = null;
        building = false;
        int number = 0;
        for (Player player : points.keySet()) {
            Location corner = sky().add(number % 4 * 14, 0, number / 4 * 14);
            number++;
            change(corner.clone().add(-3, 0, -3), SIZE + 6, 1, SIZE + 6, Material.OAK_PLANKS);
            change(corner, SIZE, 1, SIZE, Material.QUARTZ_BLOCK);
            places.put(player.getUniqueId(), corner);
        }
        floor = sky().getY() - 5;
    }

    @Override
    Location spawnOf(Player player) {
        return places.get(player.getUniqueId()).clone().add(SIZE / 2.0, 1, -1.5);
    }

    @Override
    void equip(Player player) {
        if (pattern == null || !building && left <= 0) {
            show();
        }
    }

    private Block block(Player player, int field) {
        return places.get(player.getUniqueId()).getBlock().getRelative(field % SIZE, 1, field / SIZE);
    }

    static Material[] create(int blocks) {
        Material[] result = new Material[SIZE * SIZE];
        Arrays.fill(result, Material.AIR);
        List<Integer> fields = new ArrayList<>();
        for (int field = 0; field < result.length; field++) {
            fields.add(field);
        }
        Collections.shuffle(fields);
        for (int field : fields.subList(0, Math.min(blocks, fields.size()))) {
            result[field] = BLOCKS.get(ThreadLocalRandom.current().nextInt(BLOCKS.size()));
        }
        return result;
    }

    private void show() {
        round++;
        building = false;
        left = Math.max(1, plugin.getConfig().getInt("look", 6));
        pattern = create(4 + round * 2);
        for (Player player : points.keySet()) {
            player.getInventory().clear();
            for (int field = 0; field < pattern.length; field++) {
                change(block(player, field), pattern[field]);
            }
            player.sendMessage(ChatColor.YELLOW + "Remember this pattern!");
        }
    }

    private void build() {
        building = true;
        left = Math.max(5, plugin.getConfig().getInt("build", 25));
        for (Player player : points.keySet()) {
            for (int field = 0; field < pattern.length; field++) {
                change(block(player, field), Material.AIR);
            }
            BLOCKS.forEach(type -> player.getInventory().addItem(new ItemStack(type, 32)));
            player.sendMessage(ChatColor.GREEN + "Build it!");
        }
    }

    int mistakes(Player player) {
        return (int) IntStream.range(0, pattern.length)
                .filter(field -> block(player, field).getType() != pattern[field]).count();
    }

    @Override
    void tick() {
        left--;
        boolean allReady = building && points.keySet().stream().allMatch(player -> mistakes(player) == 0);
        if (left > 0 && !allReady) {
            return;
        }
        if (!building) {
            build();
            return;
        }
        judge();
        if (isRunning()) {
            show();
        }
    }

    void judge() {
        Map<Player, Integer> mistakes = new LinkedHashMap<>();
        points.keySet().forEach(player -> mistakes.put(player, mistakes(player)));
        mistakes.forEach((player, count) -> player.sendMessage(ChatColor.AQUA + "Mistakes: " + count));
        int worst = Collections.max(mistakes.values());
        List<Player> losers = mistakes.keySet().stream().filter(player -> mistakes.get(player) == worst).toList();
        // When all are equally good, nobody has to go
        if (losers.size() < mistakes.size()) {
            losers.forEach(player -> out(player, player.getName() + " made the most mistakes."));
        }
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        Location corner = places.get(player.getUniqueId());
        int x = block.getX() - corner.getBlockX();
        int z = block.getZ() - corner.getBlockZ();
        return building && x >= 0 && z >= 0 && x < SIZE && z < SIZE && block.getY() == corner.getBlockY() + 1;
    }

    @EventHandler
    public void onHitBlock(BlockDamageEvent event) {
        if (points.containsKey(event.getPlayer()) && allowsBlock(event.getPlayer(), event.getBlock())) {
            event.setInstaBreak(true);
        }
    }
}
