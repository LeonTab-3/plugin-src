package com.leontab.teleportpads;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeleportPadsPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Location> first = new HashMap<>();
    private final Map<UUID, Long> lastJumps = new HashMap<>();
    private DataFile data; // "world,x,y,z": the text of the other end

    @Override
    public void onEnable() {
        data = new DataFile(this, "pads.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static String textOf(Location location) {
        return location.getWorld().getName().replace('.', '_') + "," + location.getBlockX() + "," + location.getBlockY()
                + "," + location.getBlockZ();
    }

    private static Location locationOf(String text) {
        String[] parts = text.split(",");
        World world = Bukkit.getWorlds().stream().filter(other -> other.getName().replace('.', '_').equals(parts[0]))
                .findFirst().orElse(null);
        return world == null ? null : new Location(world, Integer.parseInt(parts[1]) + 0.5, Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]) + 0.5);
    }

    static boolean isPad(Block block) {
        return block.getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE
                && block.getRelative(BlockFace.DOWN).getType() == Material.GOLD_BLOCK;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can link pads.");
            return true;
        }
        Block block = player.getLocation().getBlock();
        Location start = first.get(player.getUniqueId());
        if (!isPad(block)) {
            player.sendMessage(ChatColor.RED + "Stand on a gold pressure plate on top of a gold block.");
        } else if (data.yaml.contains(textOf(block.getLocation()))) {
            player.sendMessage(ChatColor.RED + "This pad is already linked.");
        } else if (start == null || start.equals(block.getLocation()) || !isPad(start.getBlock())) {
            first.put(player.getUniqueId(), block.getLocation());
            player.sendMessage(ChatColor.YELLOW + "Now stand on the other pad and use /pad again.");
        } else {
            first.remove(player.getUniqueId());
            data.yaml.set(textOf(start), textOf(block.getLocation()));
            data.yaml.set(textOf(block.getLocation()), textOf(start));
            data.save();
            player.sendMessage(ChatColor.GREEN + "Both pads are linked!");
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onStep(PlayerInteractEvent event) {
        if (event.getAction() != Action.PHYSICAL || event.getClickedBlock() == null
                || !isPad(event.getClickedBlock())) {
            return;
        }
        Player player = event.getPlayer();
        String other = data.yaml.getString(textOf(event.getClickedBlock().getLocation()));
        // Otherwise the plate at the other end would send the player back at once
        // Not the time of the world, because that one can stand still
        long now = getServer().getCurrentTick();
        Long last = lastJumps.get(player.getUniqueId());
        if (other == null || last != null && Math.abs(now - last) < 40) {
            if (last != null) {
                lastJumps.put(player.getUniqueId(), now);
            }
            return;
        }
        Location target = locationOf(other);
        if (target != null) {
            target.setYaw(player.getLocation().getYaw());
            target.setPitch(player.getLocation().getPitch());
            lastJumps.put(player.getUniqueId(), now);
            player.teleport(target);
            player.playSound(target, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.5f);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        for (Block block : List.of(event.getBlock(), event.getBlock().getRelative(BlockFace.UP))) {
            String text = textOf(block.getLocation());
            if (isPad(block) && data.yaml.contains(text)) {
                data.yaml.set(data.yaml.getString(text), null);
                data.yaml.set(text, null);
                data.save();
                event.getPlayer().sendMessage(ChatColor.YELLOW + "This link is gone.");
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        first.remove(event.getPlayer().getUniqueId());
        lastJumps.remove(event.getPlayer().getUniqueId());
    }
}
