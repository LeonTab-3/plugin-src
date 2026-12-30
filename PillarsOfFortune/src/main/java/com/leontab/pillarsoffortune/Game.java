package com.leontab.pillarsoffortune;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final int HEIGHT = 12;

    private final List<Material> items = new ArrayList<>();
    private final Map<UUID, Location> pillars = new HashMap<>();
    private Location center;

    Game(JavaPlugin plugin) {
        super(plugin, "Pillars of Fortune", "pillars", 2);
        for (Material material : Material.values()) {
            // Things that only the team may have or that end the round at once
            if (material.isItem() && !material.isAir() && !material.isLegacy()
                    && !material.name().matches(".*(COMMAND|STRUCTURE|JIGSAW|BARRIER|BEDROCK|LIGHT|DEBUG|SPAWN_EGG"
                    + "|PORTAL|SHULKER|SPAWNER|BUNDLE|REINFORCED|KNOWLEDGE|ELYTRA|WITHER).*")) {
                items.add(material);
            }
        }
    }

    @Override
    void prepare() {
        center = sky();
        pillars.clear();
        floor = center.getY() - HEIGHT - 5;
        double distance = Math.max(5, points.size() * 5 / Math.PI / 2);
        int number = 0;
        for (Player player : points.keySet()) {
            double angle = Math.PI * 2 * number++ / points.size();
            Location top = center.clone().add(Math.round(Math.cos(angle) * distance), 0,
                    Math.round(Math.sin(angle) * distance));
            change(top.clone().subtract(0, HEIGHT - 1, 0), 1, HEIGHT, 1, Material.BEDROCK);
            pillars.put(player.getUniqueId(), top);
        }
    }

    @Override
    Location spawnOf(Player player) {
        return pillars.get(player.getUniqueId()).clone().add(0.5, 1, 0.5);
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.YELLOW + "Do not fall! The first item comes soon.");
    }

    @Override
    void tick() {
        if (seconds % Math.max(1, plugin.getConfig().getInt("item-seconds", 5)) == 0) {
            points.keySet().forEach(player -> player.getInventory().addItem(new ItemStack(randomItem())));
        }
    }

    Material randomItem() {
        return items.get(ThreadLocalRandom.current().nextInt(items.size()));
    }

    @Override
    boolean allowsItems() {
        return true;
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        return block.getType() != Material.BEDROCK && block.getLocation().distance(center) < 60;
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return true;
    }

    @Override
    void died(Player victim, Player killer) {
        out(victim, victim.getName() + " died.");
    }

    @Override
    void fell(Player player) {
        out(player, player.getName() + " fell down.");
    }

    @Override
    void timeUp() {
        finish(List.of());
    }
}
