package com.leontab.orealert;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Players who see ores through walls find many more veins than others. This only informs, it punishes nobody. */
public class OreAlertPlugin extends JavaPlugin implements Listener {

    // Ores of one vein are never further apart than this
    private static final int VEIN_SIZE = 6;

    private record Vein(Location location, long time) {
    }

    private final Map<Material, Integer> limits = new EnumMap<>(Material.class);
    private final Map<UUID, Map<Material, Deque<Vein>>> found = new HashMap<>();
    // Ores that players placed themselves
    private final Set<Location> placed = new HashSet<>();
    private long windowMillis;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        windowMillis = Math.max(1, getConfig().getInt("minutes", 10)) * 60_000L;
        ConfigurationSection veins = getConfig().getConfigurationSection("veins");
        if (veins != null) {
            for (String name : veins.getKeys(false)) {
                Material material = Material.matchMaterial(name);
                if (material == null || !material.isBlock() || veins.getInt(name) < 1) {
                    getLogger().warning("The entry \"" + name + "\" in the config.yml is wrong.");
                } else {
                    limits.put(material, veins.getInt(name));
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (limits.containsKey(event.getBlockPlaced().getType())) {
            placed.add(event.getBlockPlaced().getLocation());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Player player = event.getPlayer();
        Integer limit = limits.get(block.getType());
        if (limit == null || placed.remove(block.getLocation()) || player.getGameMode() == GameMode.CREATIVE
                || player.hasPermission("orealert.ignore")) {
            return;
        }
        Deque<Vein> veins = found.computeIfAbsent(player.getUniqueId(), id -> new EnumMap<>(Material.class))
                .computeIfAbsent(block.getType(), type -> new ArrayDeque<>());
        long now = clock.millis();
        while (!veins.isEmpty() && now - veins.peekFirst().time() > windowMillis) {
            veins.removeFirst();
        }
        if (veins.stream().anyMatch(vein -> isSameVein(vein.location(), block.getLocation()))) {
            return;
        }
        veins.addLast(new Vein(block.getLocation(), now));
        if (veins.size() >= limit) {
            alert(player, block, veins.size());
            veins.clear(); // The next message only comes after just as many new veins
        }
    }

    private static boolean isSameVein(Location first, Location second) {
        return first.getWorld().equals(second.getWorld()) && first.distance(second) <= VEIN_SIZE;
    }

    private void alert(Player player, Block block, int count) {
        String message = player.getName() + " found " + count + " veins of "
                + block.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ') + " within "
                + windowMillis / 60_000 + " minutes. Last one: " + block.getX() + " " + block.getY() + " "
                + block.getZ() + " in " + block.getWorld().getName();
        getLogger().info(message);
        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("orealert.notify")) {
                staff.sendMessage(ChatColor.RED + "[OreAlert] " + ChatColor.WHITE + message);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Rejoining must not reset the count, so only old entries go away
        found.values().forEach(map -> map.values().removeIf(
                veins -> veins.isEmpty() || clock.millis() - veins.peekLast().time() > windowMillis));
        found.values().removeIf(Map::isEmpty);
    }
}
