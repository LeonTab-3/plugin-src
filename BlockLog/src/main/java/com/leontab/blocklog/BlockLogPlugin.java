package com.leontab.blocklog;

import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** The changes are saved inside the chunks, so they disappear together with the world and need no database. */
public class BlockLogPlugin extends JavaPlugin implements Listener {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int SHOWN = 6;

    private final Set<UUID> looking = new HashSet<>();
    private NamespacedKey logKey;
    private int maxChanges;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // A chunk must not become too big to save
        maxChanges = Math.max(10, Math.min(2000, getConfig().getInt("changes-per-chunk", 400)));
        logKey = new NamespacedKey(this, "log");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can click blocks.");
        } else if (looking.remove(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "The lookup is off.");
        } else {
            looking.add(player.getUniqueId());
            player.sendMessage(ChatColor.GREEN + "Left-click a block to see what happened there. Right-click shows the"
                    + " place next to it. Turn it off with /blocklog.");
        }
        return true;
    }

    private static String placeOf(Block block) {
        return (block.getX() & 15) + "," + block.getY() + "," + (block.getZ() & 15);
    }

    private List<String> read(Chunk chunk) {
        String text = chunk.getPersistentDataContainer().get(logKey, PersistentDataType.STRING);
        return text == null ? new ArrayList<>() : new ArrayList<>(List.of(text.split("\n")));
    }

    private void remember(Block block, Player player, String what, Material type) {
        List<String> lines = read(block.getChunk());
        lines.add(placeOf(block) + " " + LocalDateTime.now().format(TIME) + " " + player.getName() + " " + what + " "
                + type.getKey().getKey());
        if (lines.size() > maxChanges) {
            lines = lines.subList(lines.size() - maxChanges, lines.size());
        }
        block.getChunk().getPersistentDataContainer().set(logKey, PersistentDataType.STRING, String.join("\n", lines));
    }

    /** Returns the changes at a block, the newest last. */
    List<String> storyOf(Block block) {
        String start = placeOf(block) + " ";
        return read(block.getChunk()).stream().filter(line -> line.startsWith(start))
                .map(line -> line.substring(start.length())).toList();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        remember(event.getBlock(), event.getPlayer(), "placed", event.getBlock().getType());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        remember(event.getBlock(), event.getPlayer(), "broke", event.getBlock().getType());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        if (block == null || !looking.contains(player.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            block = block.getRelative(event.getBlockFace());
        }
        List<String> story = storyOf(block);
        player.sendMessage(ChatColor.GOLD + "Block at " + block.getX() + ", " + block.getY() + ", " + block.getZ()
                + ":");
        if (story.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "Nobody changed anything here.");
        }
        story.subList(Math.max(0, story.size() - SHOWN), story.size())
                .forEach(line -> player.sendMessage(ChatColor.WHITE + line));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        looking.remove(event.getPlayer().getUniqueId());
    }
}
