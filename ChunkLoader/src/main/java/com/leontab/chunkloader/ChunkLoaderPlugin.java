package com.leontab.chunkloader;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChunkLoaderPlugin extends JavaPlugin implements Listener {

    private SpecialItem item;
    private DataFile data; // "<world>,<x>,<y>,<z>" with the uuid of the owner
    private int maxLoaders;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxLoaders = Math.max(0, getConfig().getInt("max-loaders", 3));
        data = new DataFile(this, "loaders.yml");
        item = new SpecialItem(this, "chunkloader", Material.LODESTONE, "Chunk loader", "Keeps its chunk running")
                .craftedFrom(1, "ODO", "DED", "ODO", Map.of('O', Material.OBSIDIAN, 'D', Material.DIAMOND, 'E',
                        Material.ENDER_EYE));
        getServer().getPluginManager().registerEvents(this, this);
        // The worlds of other plugins are only loaded after all plugins have started
        getServer().getScheduler().runTask(this, () -> data.yaml.getKeys(false).forEach(this::load));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return item.give(sender, args);
    }

    private static String nameOf(Block block) {
        return block.getWorld().getUID() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }

    private void load(String name) {
        String[] parts = name.split(",");
        World world = Bukkit.getWorld(UUID.fromString(parts[0]));
        if (world != null) {
            // The server lets go of these tickets by itself when the plugin stops
            world.addPluginChunkTicket(Integer.parseInt(parts[1]) >> 4, Integer.parseInt(parts[3]) >> 4, this);
        }
    }

    int countOf(Player player) {
        String id = player.getUniqueId().toString();
        return (int) data.yaml.getKeys(false).stream().filter(name -> id.equals(data.yaml.getString(name))).count();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!item.is(event.getItemInHand())) {
            return;
        }
        if (countOf(player) >= maxLoaders) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You already have " + maxLoaders + " chunk loaders.");
            return;
        }
        data.yaml.set(nameOf(event.getBlock()), player.getUniqueId().toString());
        data.save();
        load(nameOf(event.getBlock()));
        player.sendMessage(ChatColor.GREEN + "This chunk keeps running now.");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        String name = nameOf(block);
        if (!data.yaml.contains(name)) {
            return;
        }
        data.yaml.set(name, null);
        data.save();
        String start = block.getWorld().getUID() + ",";
        boolean another = data.yaml.getKeys(false).stream().filter(other -> other.startsWith(start))
                .map(other -> other.split(",")).anyMatch(parts -> Integer.parseInt(parts[1]) >> 4 == block.getX() >> 4
                        && Integer.parseInt(parts[3]) >> 4 == block.getZ() >> 4);
        if (!another) {
            block.getWorld().removePluginChunkTicket(block.getX() >> 4, block.getZ() >> 4, this);
        }
        event.setDropItems(false);
        block.getWorld().dropItemNaturally(block.getLocation(), item.create(1));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPush(BlockPistonExtendEvent event) {
        event.setCancelled(hasLoader(event.getBlocks()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPull(BlockPistonRetractEvent event) {
        event.setCancelled(hasLoader(event.getBlocks()));
    }

    private boolean hasLoader(List<Block> blocks) {
        return blocks.stream().anyMatch(block -> data.yaml.contains(nameOf(block)));
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> data.yaml.contains(nameOf(block)));
    }

    /** Beds in the Nether. */
    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> data.yaml.contains(nameOf(block)));
    }
}
