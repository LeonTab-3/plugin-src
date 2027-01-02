package com.leontab.safebeds;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.stream.Stream;

public class SafeBedsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "bed");
        getServer().getPluginManager().registerEvents(this, this);
    }

    static boolean isBed(Block block) {
        return block.getType().name().endsWith("_BED");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || !isBed(block)
                || block.getWorld().getEnvironment() == World.Environment.NORMAL) {
            return;
        }
        event.setCancelled(true);
        if (event.getHand() == EquipmentSlot.HAND) {
            remember(event.getPlayer(), block);
        }
    }

    void remember(Player player, Block block) {
        Location stand = player.getLocation();
        player.getPersistentDataContainer().set(key, PersistentDataType.STRING, block.getX() + ";" + block.getY() + ";"
                + block.getZ() + ";" + stand.getBlockX() + ";" + stand.getBlockY() + ";" + stand.getBlockZ() + ";"
                + block.getWorld().getName());
        player.sendMessage(ChatColor.GREEN + "You come back here when you die in this world.");
    }

    /** Returns where the player stood at the bed, or null if there is no bed in this world. */
    Location placeFor(Player player, World died) {
        String text = player.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (text == null) {
            return null;
        }
        String[] parts = text.split(";", 7);
        if (!died.getName().equals(parts[6])) {
            return null;
        }
        int[] numbers = Stream.of(parts).limit(6).mapToInt(Integer::parseInt).toArray();
        if (!isBed(died.getBlockAt(numbers[0], numbers[1], numbers[2]))) {
            player.sendMessage(ChatColor.RED + "Your bed is gone.");
            player.getPersistentDataContainer().remove(key);
            return null;
        }
        return new Location(died, numbers[3] + 0.5, numbers[4], numbers[5] + 0.5);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        // Leaving the End is a respawn too, and nobody wants to stay there forever
        Location place = event.getRespawnReason() != PlayerRespawnEvent.RespawnReason.DEATH ? null
                : placeFor(event.getPlayer(), event.getPlayer().getWorld());
        if (place != null) {
            event.setRespawnLocation(place);
        }
    }
}
