package com.leontab.animalfeeder;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AnimalFeederPlugin extends JavaPlugin implements Listener {

    private final Set<Block> feeders = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                search(chunk);
            }
        }
        getServer().getScheduler().runTaskTimer(this, () -> List.copyOf(feeders).forEach(this::feed), 200, 200);
    }

    private void search(Chunk chunk) {
        for (BlockState state : chunk.getTileEntities()) {
            if (isFeeder(state)) {
                feeders.add(state.getBlock());
            }
        }
    }

    static boolean isFeeder(BlockState state) {
        return state instanceof Barrel barrel && "Feeder".equalsIgnoreCase(barrel.getCustomName());
    }

    @EventHandler
    public void onLoad(ChunkLoadEvent event) {
        if (!event.isNewChunk()) {
            search(event.getChunk());
        }
    }

    @EventHandler
    public void onUnload(ChunkUnloadEvent event) {
        feeders.removeIf(block -> block.getX() >> 4 == event.getChunk().getX()
                && block.getZ() >> 4 == event.getChunk().getZ() && block.getWorld().equals(event.getWorld()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (isFeeder(event.getBlock().getState())) {
            feeders.add(event.getBlock());
            event.getPlayer().sendMessage(ChatColor.GREEN + "Fill it with food for your animals.");
        }
    }

    private void feed(Block block) {
        if (!isFeeder(block.getState())) {
            feeders.remove(block);
            return;
        }
        Inventory food = ((Barrel) block.getState()).getInventory();
        double radius = Math.max(1, Math.min(32, getConfig().getDouble("radius", 8)));
        Map<EntityType, List<Animals>> kinds = new HashMap<>();
        for (Entity entity : block.getWorld().getNearbyEntities(block.getLocation().add(0.5, 0.5, 0.5), radius, radius,
                radius)) {
            if (entity instanceof Animals animal) {
                kinds.computeIfAbsent(animal.getType(), type -> new ArrayList<>()).add(animal);
            }
        }
        for (List<Animals> animals : kinds.values()) {
            List<Animals> ready = animals.stream().filter(animal -> animal.canBreed() && !animal.isLoveMode())
                    .limit(2).toList();
            if (ready.size() == 2 && animals.size() < Math.max(2, getConfig().getInt("max-animals", 16))) {
                feedPair(food, ready);
            }
        }
    }

    private static void feedPair(Inventory food, List<Animals> pair) {
        for (int slot = 0; slot < food.getSize(); slot++) {
            ItemStack item = food.getItem(slot);
            if (item != null && item.getAmount() >= 2 && pair.get(0).isBreedItem(item)) {
                item.setAmount(item.getAmount() - 2);
                food.setItem(slot, item);
                pair.forEach(animal -> animal.setLoveModeTicks(600));
                return;
            }
        }
    }
}
