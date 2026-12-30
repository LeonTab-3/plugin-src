package com.leontab.microgames;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    enum Task {
        SNEAK("Sneak!"), JUMP("Jump!"), LOOK_UP("Look at the sky!"), LOOK_DOWN("Look at your feet!"),
        DROP("Press the key to drop the item!"), HIT("Swing your arm!"), SPRINT("Sprint!"),
        SLOT_NINE("Choose the last slot of your hotbar!"), WAIT("Do not do anything, do not even look around!");

        private final String text;

        Task(String text) {
            this.text = text;
        }
    }

    private final Set<UUID> done = new HashSet<>();
    private final Set<UUID> moved = new HashSet<>();
    Task task;

    Game(JavaPlugin plugin) {
        super(plugin, "Micro Games", "microgames", 2);
    }

    @Override
    void prepare() {
        task = null;
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, new ItemStack(Material.STICK));
        player.getInventory().setHeldItemSlot(0);
        player.sendMessage(ChatColor.YELLOW + "Get ready!");
    }

    @Override
    void tick() {
        if (seconds % Math.max(2, plugin.getConfig().getInt("task-seconds", 5)) != 0) {
            return;
        }
        if (task != null) {
            count();
        }
        if (isRunning()) {
            next(Task.values()[ThreadLocalRandom.current().nextInt(Task.values().length)]);
        }
    }

    void next(Task next) {
        task = next;
        done.clear();
        moved.clear();
        for (Player player : points.keySet()) {
            player.getInventory().setHeldItemSlot(0);
            player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + task.text);
            player.sendTitle(ChatColor.GOLD + task.text, "", 0, 40, 10);
        }
    }

    void count() {
        int goal = Math.max(1, plugin.getConfig().getInt("points-to-win", 10));
        for (Player player : List.copyOf(points.keySet())) {
            if (task == Task.WAIT ? !moved.contains(player.getUniqueId()) : done.contains(player.getUniqueId())) {
                if (score(player, 1, goal)) {
                    return;
                }
            } else {
                player.sendMessage(ChatColor.RED + "No point this time.");
            }
        }
    }

    private void did(Player player, Task action) {
        if (points.containsKey(player)) {
            moved.add(player.getUniqueId());
            if (action == task && done.add(player.getUniqueId())) {
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 2);
            }
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (event.isSneaking()) {
            did(event.getPlayer(), Task.SNEAK);
        }
    }

    @EventHandler
    public void onSprint(PlayerToggleSprintEvent event) {
        if (event.isSprinting()) {
            did(event.getPlayer(), Task.SPRINT);
        }
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent event) {
        did(event.getPlayer(), Task.HIT);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onThrow(PlayerDropItemEvent event) {
        did(event.getPlayer(), Task.DROP);
    }

    @EventHandler
    public void onSlot(PlayerItemHeldEvent event) {
        if (event.getNewSlot() == 8) {
            did(event.getPlayer(), Task.SLOT_NINE);
        }
    }

    @EventHandler
    public void onLook(PlayerMoveEvent event) {
        if (event.getTo() == null) {
            return;
        }
        if (event.getTo().getY() > event.getFrom().getY() + 0.3) {
            did(event.getPlayer(), Task.JUMP);
        }
        float pitch = event.getTo().getPitch();
        did(event.getPlayer(), pitch < -70 ? Task.LOOK_UP : pitch > 70 ? Task.LOOK_DOWN : null);
    }
}
