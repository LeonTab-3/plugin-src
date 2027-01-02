package com.leontab.wirelessredstone;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class WirelessRedstonePlugin extends JavaPlugin implements Listener {

    private static final int CHECK_TICKS = 4;

    private record Sender(Location place, String channel) {
    }

    private final Set<Sender> senders = new HashSet<>();
    private final Set<Sender> receivers = new HashSet<>();
    private final Map<String, List<String>> missing = new HashMap<>(); // Lines of worlds that are not loaded
    private DataFile data; // "send" and "receive": lists of "world,x,y,z,channel"

    @Override
    public void onEnable() {
        data = new DataFile(this, "signs.yml");
        // The worlds of other plugins are only loaded after all plugins have started
        getServer().getScheduler().runTask(this, () -> {
            load("send", senders);
            load("receive", receivers);
        });
        getServer().getScheduler().runTaskTimer(this, this::update, CHECK_TICKS, CHECK_TICKS);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void load(String name, Set<Sender> signs) {
        for (String line : data.yaml.getStringList(name)) {
            String[] parts = line.split(",", 5);
            World world = Bukkit.getWorld(UUID.fromString(parts[0]));
            if (world != null) {
                signs.add(new Sender(new Location(world, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3])), parts[4]));
            } else {
                // The next save must not forget the signs of a world that is missing today
                missing.computeIfAbsent(name, kind -> new ArrayList<>()).add(line);
            }
        }
    }

    private void save() {
        for (Map.Entry<String, Set<Sender>> entry : Map.of("send", senders, "receive", receivers).entrySet()) {
            List<String> lines = new ArrayList<>(missing.getOrDefault(entry.getKey(), List.of()));
            lines.addAll(entry.getValue().stream().map(sign -> sign.place().getWorld().getUID() + ","
                    + sign.place().getBlockX() + "," + sign.place().getBlockY() + "," + sign.place().getBlockZ() + ","
                    + sign.channel()).toList());
            data.yaml.set(entry.getKey(), lines);
        }
        data.save();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onWrite(SignChangeEvent event) {
        Location place = event.getBlock().getLocation();
        String kind = String.valueOf(event.getLine(0)).trim().toLowerCase(Locale.ROOT);
        String channel = String.valueOf(event.getLine(1)).trim().toLowerCase(Locale.ROOT);
        senders.removeIf(sign -> sign.place().equals(place));
        receivers.removeIf(sign -> sign.place().equals(place));
        if (!channel.isEmpty() && (kind.equals("[send]") || kind.equals("[receive]"))) {
            (kind.equals("[send]") ? senders : receivers).add(new Sender(place, channel));
            event.getPlayer().sendMessage(ChatColor.GREEN + "This sign uses the channel " + channel + ".");
        }
        save();
    }

    private static boolean isLoaded(Location place) {
        return place.getWorld().isChunkLoaded(place.getBlockX() >> 4, place.getBlockZ() >> 4);
    }

    private void update() {
        if (receivers.isEmpty()) {
            return;
        }
        boolean changed = removeBroken(senders) | removeBroken(receivers);
        Set<String> powered = new HashSet<>();
        for (Sender sender : senders) {
            if (isLoaded(sender.place()) && isPowered(sender.place().getBlock())) {
                powered.add(sender.channel());
            }
        }
        for (Sender receiver : receivers) {
            if (isLoaded(receiver.place())) {
                setTorch(receiver.place().getBlock().getRelative(BlockFace.UP), powered.contains(receiver.channel()));
            }
        }
        if (changed) {
            save();
        }
    }

    boolean isPowered(Block block) {
        return block.isBlockPowered() || block.isBlockIndirectlyPowered();
    }

    private boolean removeBroken(Set<Sender> signs) {
        return signs.removeIf(sign -> isLoaded(sign.place())
                && !Tag.ALL_SIGNS.isTagged(sign.place().getBlock().getType()));
    }

    /** Only air and redstone torches are changed, so nothing else can disappear. */
    static void setTorch(Block block, boolean on) {
        if (on && block.getType().isAir()) {
            block.setType(Material.REDSTONE_TORCH, false);
            // The neighbors have to notice the signal
            block.getState().update(true, true);
        } else if (!on && block.getType() == Material.REDSTONE_TORCH) {
            block.setType(Material.AIR);
        }
    }

    /** The torch belongs to the sign and is no free item. */
    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Location below = event.getBlock().getRelative(BlockFace.DOWN).getLocation();
        if (event.getBlock().getType() == Material.REDSTONE_TORCH
                && receivers.stream().anyMatch(sign -> sign.place().equals(below))) {
            event.setCancelled(true);
        }
        if (receivers.stream().anyMatch(sign -> sign.place().equals(event.getBlock().getLocation()))) {
            setTorch(event.getBlock().getRelative(BlockFace.UP), false);
        }
    }
}
