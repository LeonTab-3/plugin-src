package com.leontab.starfall;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class StarFallPlugin extends JavaPlugin implements Listener {

    private final List<ItemStack> wishes = new ArrayList<>();
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "star");
        for (String text : getConfig().getStringList("wishes")) {
            ItemStack item = Items.parse(this, text);
            if (item != null) {
                wishes.add(item);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (World world : Bukkit.getWorlds()) {
                List<Player> players = world.getPlayers();
                ThreadLocalRandom random = ThreadLocalRandom.current();
                if (isStarry(world) && !players.isEmpty() && random.nextDouble(100) < getConfig().getDouble("chance",
                        15)) {
                    Location near = players.get(random.nextInt(players.size())).getLocation();
                    fall(near.add(random.nextInt(-40, 41), 0, random.nextInt(-40, 41)));
                }
            }
        }, 1200, 1200);
    }

    static boolean isStarry(World world) {
        return world.getEnvironment() == World.Environment.NORMAL && !world.hasStorm() && world.getTime() > 13_500
                && world.getTime() < 22_500;
    }

    Item fall(Location place) {
        World world = place.getWorld();
        // Not into land that nobody has loaded
        if (!world.isChunkLoaded(place.getBlockX() >> 4, place.getBlockZ() >> 4)) {
            return null;
        }
        place.setY(Math.min(world.getMaxHeight() - 1, world.getHighestBlockYAt(place) + 60));
        ItemStack star = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = star.getItemMeta();
        meta.setDisplayName(ChatColor.YELLOW + "Shooting star");
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        star.setItemMeta(meta);
        Item item = world.dropItem(place, star);
        item.setGlowing(true);
        for (Player player : world.getPlayers()) {
            player.sendMessage(ChatColor.YELLOW + "A shooting star! Find it and make a wish.");
            player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1);
        }
        return item;
    }

    private boolean isStar(ItemStack item) {
        return item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!isStar(event.getItem().getItemStack())) {
            return;
        }
        // Monsters and hoppers must not get it, and it never is a real nether star
        event.setCancelled(true);
        if (event.getEntity() instanceof Player player) {
            event.getItem().remove();
            if (!wishes.isEmpty()) {
                Items.give(player, wishes.get(ThreadLocalRandom.current().nextInt(wishes.size())));
            }
            player.sendMessage(ChatColor.YELLOW + "Your wish came true!");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHopper(InventoryPickupItemEvent event) {
        if (isStar(event.getItem().getItemStack())) {
            event.setCancelled(true);
        }
    }
}
