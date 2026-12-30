package com.leontab.lavafishing;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class LavaFishingPlugin extends JavaPlugin implements Listener {

    private final List<ItemStack> catches = new ArrayList<>();
    private final Set<UUID> bites = new HashSet<>(); // Players who can pull now
    private final Map<FishHook, Integer> waiting = new HashMap<>(); // Ticks until something bites

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String text : getConfig().getStringList("catches")) {
            ItemStack item = Items.parse(this, text);
            if (item != null) {
                catches.add(item);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::waitForBites, 5, 5);
    }

    private int newTime() {
        int min = Math.max(1, Math.min(600, getConfig().getInt("min-seconds", 8)));
        int max = Math.max(min, Math.min(600, getConfig().getInt("max-seconds", 25)));
        return ThreadLocalRandom.current().nextInt(min * 20, max * 20 + 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        FishHook hook = event.getHook();
        if (event.getState() == PlayerFishEvent.State.FISHING) {
            waiting.put(hook, newTime());
            return;
        }
        waiting.remove(hook);
        if (bites.remove(event.getPlayer().getUniqueId())) {
            reward(event.getPlayer());
        }
    }

    void reward(Player player) {
        if (!catches.isEmpty()) {
            // The later ones are rarer: the smaller of two random numbers
            ThreadLocalRandom random = ThreadLocalRandom.current();
            ItemStack item = catches.get(Math.min(random.nextInt(catches.size()), random.nextInt(catches.size())));
            Items.give(player, item);
            player.giveExp(3);
            player.sendMessage(ChatColor.GOLD + "You caught " + item.getAmount() + " "
                    + item.getType().getKey().getKey().replace('_', ' ') + "!");
        }
    }

    private void waitForBites() {
        waiting.keySet().removeIf(hook -> !hook.isValid());
        for (Map.Entry<FishHook, Integer> entry : waiting.entrySet()) {
            FishHook hook = entry.getKey();
            if (hook.getLocation().getBlock().getType() != Material.LAVA
                    || !(hook.getShooter() instanceof Player player)) {
                continue;
            }
            // Lava has no surface for hooks, so it is held up
            hook.setFireTicks(0);
            hook.setVelocity(new Vector(0, 0.08, 0));
            int left = entry.getValue() - 5;
            if (left <= 0 && left > -5) {
                bites.add(player.getUniqueId());
                hook.getWorld().playSound(hook.getLocation(), Sound.ITEM_BUCKET_FILL_LAVA, 1, 1.5f);
                hook.getWorld().spawnParticle(Particle.LAVA, hook.getLocation(), 20);
                player.sendMessage(ChatColor.RED + "Something bites!");
            } else if (left <= -30) {
                bites.remove(player.getUniqueId());
                left = newTime();
            }
            entry.setValue(left);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        bites.remove(event.getPlayer().getUniqueId());
    }
}
