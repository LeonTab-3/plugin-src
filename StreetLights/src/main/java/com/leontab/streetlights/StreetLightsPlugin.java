package com.leontab.streetlights;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Lightable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class StreetLightsPlugin extends JavaPlugin implements Listener {

    private DataFile data;
    private final Set<String> lamps = new HashSet<>();

    @Override
    public void onEnable() {
        data = new DataFile(this, "lamps.yml");
        lamps.addAll(data.yaml.getStringList("lamps"));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::check, 100, 100);
    }

    private static String nameOf(Block block) {
        return block.getWorld().getUID() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }

    boolean isLight(Block block) {
        return lamps.contains(nameOf(block));
    }

    private void save() {
        data.yaml.set("lamps", List.copyOf(lamps));
        data.save();
    }

    static boolean isDark(World world) {
        return world.getTime() >= 12500 && world.getTime() < 23500 || world.isThundering();
    }

    private static boolean isOnPost(Block block) {
        String below = block.getRelative(BlockFace.DOWN).getType().name();
        return block.getType() == Material.REDSTONE_LAMP && (below.endsWith("_FENCE") || below.endsWith("_WALL")
                || below.equals("CHAIN"));
    }

    private void check() {
        boolean isChanged = false;
        for (String name : List.copyOf(lamps)) {
            String[] parts = name.split(",");
            World world = getServer().getWorld(UUID.fromString(parts[0]));
            int x = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[3]);
            if (world == null || !world.isChunkLoaded(x >> 4, z >> 4)) {
                continue;
            }
            Block block = world.getBlockAt(x, Integer.parseInt(parts[2]), z);
            if (!isOnPost(block)) {
                isChanged |= lamps.remove(name);
            } else {
                light(block, isDark(world));
            }
        }
        if (isChanged) {
            save();
        }
    }

    private void light(Block block, boolean on) {
        // A lamp with real redstone stays on during the day
        if (block.getBlockData() instanceof Lightable lamp && lamp.isLit() != on && (on || !block.isBlockPowered()
                && !block.isBlockIndirectlyPowered())) {
            lamp.setLit(on);
            block.setBlockData(lamp);
        }
    }

    private boolean add(Block block) {
        if (!isOnPost(block) || !lamps.add(nameOf(block))) {
            return false;
        }
        save();
        light(block, isDark(block.getWorld()));
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        add(event.getBlock());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getHand() == EquipmentSlot.HAND
                && event.getItem() == null && event.useInteractedBlock() != Event.Result.DENY
                && add(event.getClickedBlock())) {
            event.getPlayer().sendMessage(ChatColor.GREEN + "This lamp is a street light now.");
        }
    }

    /** Without this the lamp goes off whenever something changes next to it. */
    @EventHandler
    public void onRedstone(BlockRedstoneEvent event) {
        if (event.getNewCurrent() == 0 && event.getBlock().getType() == Material.REDSTONE_LAMP
                && isLight(event.getBlock()) && isDark(event.getBlock().getWorld())) {
            event.setNewCurrent(15);
        }
    }
}
