package com.leontab.murdermystery;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final int GOLD_FOR_BOW = 10;

    Player murderer;
    Player detective;

    Game(JavaPlugin plugin) {
        super(plugin, "Murder Mystery", "murder", 3);
    }

    @Override
    void prepare() {
        List<Player> players = new ArrayList<>(points.keySet());
        Collections.shuffle(players);
        murderer = players.get(0);
        detective = players.get(1);
    }

    @Override
    void equip(Player player) {
        if (player.equals(murderer)) {
            player.getInventory().setItem(1, new ItemStack(Material.IRON_SWORD));
            player.sendMessage(ChatColor.DARK_RED + "You are the murderer! Kill everybody and do not get caught.");
        } else if (player.equals(detective)) {
            giveBow(player);
            player.sendMessage(ChatColor.BLUE + "You are the detective! Find the murderer and shoot.");
        } else {
            player.sendMessage(ChatColor.GREEN + "You are innocent. Collect gold for a bow and trust nobody.");
        }
    }

    private static void giveBow(Player player) {
        player.getInventory().addItem(new ItemStack(Material.BOW), new ItemStack(Material.ARROW));
    }

    @Override
    boolean allowsItems() {
        return true;
    }

    @Override
    void tick() {
        if (seconds % Math.max(1, plugin.getConfig().getInt("gold-seconds", 4)) == 0) {
            Player near = List.copyOf(points.keySet()).get(ThreadLocalRandom.current().nextInt(points.size()));
            ThreadLocalRandom random = ThreadLocalRandom.current();
            Location place = near.getLocation().add(random.nextInt(-8, 9), 1, random.nextInt(-8, 9));
            if (!place.getBlock().getType().isSolid()) {
                keep(near.getWorld().dropItem(place, new ItemStack(Material.GOLD_INGOT)));
            }
        }
        for (Player player : points.keySet()) {
            if (player.getInventory().contains(Material.GOLD_INGOT, GOLD_FOR_BOW)) {
                player.getInventory().removeItem(new ItemStack(Material.GOLD_INGOT, GOLD_FOR_BOW));
                giveBow(player);
            }
        }
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        if (attacker == null || attacker.equals(victim)) {
            return false;
        }
        boolean isArrow = event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE;
        boolean isSword = attacker.getInventory().getItemInMainHand().getType() == Material.IRON_SWORD;
        if (isArrow || attacker.equals(murderer) && isSword) {
            // The damage itself is cancelled, because the dead only leave the round
            plugin.getServer().getScheduler().runTask(plugin, () -> kill(victim, attacker));
        }
        return false;
    }

    void kill(Player victim, Player killer) {
        if (!points.containsKey(victim) || !points.containsKey(killer)) {
            return;
        }
        if (victim.equals(murderer)) {
            say(ChatColor.GREEN + killer.getName() + " shot the murderer " + victim.getName() + "!");
            finish(points.keySet().stream().filter(player -> !player.equals(murderer)).toList());
            return;
        }
        out(victim, victim.getName() + " is dead.");
        if (!killer.equals(murderer)) {
            out(killer, killer.getName() + " shot an innocent player and is out.");
        }
    }

    /** The murderer wins when only one other is left, or loses by leaving. */
    @Override
    void checkLast() {
        if (!points.containsKey(murderer)) {
            finish(List.copyOf(points.keySet()));
        } else if (points.size() <= 1) {
            finish(List.of(murderer));
        }
    }

    @Override
    void timeUp() {
        finish(points.keySet().stream().filter(player -> !player.equals(murderer)).toList());
    }
}
