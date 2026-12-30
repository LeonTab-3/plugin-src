package com.leontab.assassins;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    final Map<UUID, Player> targets = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Assassins", "assassins", 2);
    }

    @Override
    void prepare() {
        targets.clear();
        // Everybody hunts the next one in a circle
        List<Player> players = new ArrayList<>(points.keySet());
        Collections.shuffle(players);
        for (int i = 0; i < players.size(); i++) {
            targets.put(players.get(i).getUniqueId(), players.get((i + 1) % players.size()));
        }
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, new ItemStack(Material.STONE_SWORD));
        player.getInventory().setItem(1, new ItemStack(Material.COMPASS));
        player.sendMessage(ChatColor.DARK_RED + "Your target: " + targets.get(player.getUniqueId()).getName());
    }

    private void newTarget(Player hunter) {
        List<Player> others = points.keySet().stream().filter(player -> !player.equals(hunter)).toList();
        if (!others.isEmpty()) {
            Player target = others.get(ThreadLocalRandom.current().nextInt(others.size()));
            targets.put(hunter.getUniqueId(), target);
            hunter.sendMessage(ChatColor.DARK_RED + "Your target: " + target.getName());
        }
    }

    @Override
    void tick() {
        for (Player player : points.keySet()) {
            Player target = targets.get(player.getUniqueId());
            if (target.getWorld().equals(player.getWorld())) {
                player.setCompassTarget(target.getLocation());
            }
        }
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return true;
    }

    @Override
    void died(Player victim, Player killer) {
        if (killer == null) {
            return;
        }
        if (victim.equals(targets.get(killer.getUniqueId()))) {
            if (!score(killer, 1, Math.max(1, plugin.getConfig().getInt("kills-to-win", 8)))) {
                newTarget(killer);
            }
        } else if (!killer.equals(targets.get(victim.getUniqueId()))) {
            points.merge(killer, -1, (points, change) -> Math.max(0, points + change));
            killer.sendMessage(ChatColor.RED + "This was the wrong one. You lose a point.");
        }
    }

    @Override
    void out(Player player, String text) {
        super.out(player, text);
        if (isRunning()) {
            points.keySet().stream().filter(hunter -> player.equals(targets.get(hunter.getUniqueId())))
                    .forEach(this::newTarget);
        }
    }
}
