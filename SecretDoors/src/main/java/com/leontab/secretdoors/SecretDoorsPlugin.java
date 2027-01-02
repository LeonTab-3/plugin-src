package com.leontab.secretdoors;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SecretDoorsPlugin extends JavaPlugin implements Listener {

    private static final List<BlockFace> SIDES = List.of(BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST,
            BlockFace.SOUTH, BlockFace.WEST);

    private SpecialItem key;
    private DataFile data;
    private final Set<String> parts = new HashSet<>();
    private final Map<Block, BlockData> open = new LinkedHashMap<>(); // How it looked before

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new SpecialItem(this, "secretkey", Material.TRIPWIRE_HOOK, "Secret key", "Right-click a wall")
                .craftedFrom(1, " G ", " E ", " S ", Map.of('G', Material.GOLD_INGOT, 'E', Material.ENDER_PEARL, 'S',
                        Material.STICK));
        data = new DataFile(this, "doors.yml");
        parts.addAll(data.yaml.getStringList("parts"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        open.forEach(Block::setBlockData);
        open.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return key.give(sender, args);
    }

    private static String nameOf(Block block) {
        return block.getWorld().getUID() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }

    boolean isPart(Block block) {
        return !parts.isEmpty() && parts.contains(nameOf(block));
    }

    private void save() {
        data.yaml.set("parts", List.copyOf(parts));
        data.save();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        if (key.is(event.getItem())) {
            event.setCancelled(true);
            if (event.getHand() == EquipmentSlot.HAND) {
                mark(event.getPlayer(), block);
            }
        } else if (isPart(block) && !event.getPlayer().isSneaking()) {
            event.setCancelled(true);
            open(block);
        }
    }

    private void mark(Player player, Block block) {
        if (parts.remove(nameOf(block))) {
            player.sendMessage(ChatColor.YELLOW + "This block is a usual one again.");
        } else if (!canOpen(block) || block.getState() instanceof TileState) {
            player.sendMessage(ChatColor.RED + "Only full blocks without anything inside can be a door.");
            return;
        } else {
            parts.add(nameOf(block));
            player.sendMessage(ChatColor.GREEN + "This block is part of a secret door now.");
        }
        save();
    }

    private static boolean canOpen(Block block) {
        return block.getType().isOccluding() && !block.getType().hasGravity() && block.getType() != Material.BEDROCK;
    }

    private void open(Block start) {
        int max = Math.max(1, Math.min(100, getConfig().getInt("max-blocks", 16)));
        Deque<Block> queue = new ArrayDeque<>(List.of(start));
        Set<Block> seen = new LinkedHashSet<>(queue);
        while (!queue.isEmpty()) {
            Block block = queue.removeFirst();
            for (BlockFace side : SIDES) {
                Block next = block.getRelative(side);
                if (seen.size() < max && isPart(next) && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        // Something else can stand there after an explosion
        seen.removeIf(block -> !canOpen(block));
        if (seen.isEmpty()) {
            return;
        }
        for (Block block : seen) {
            open.put(block, block.getBlockData());
            block.setType(Material.AIR, false);
        }
        start.getWorld().playSound(start.getLocation(), Sound.BLOCK_PISTON_CONTRACT, 0.7f, 0.7f);
        long ticks = Math.max(1, Math.min(60, getConfig().getInt("seconds", 3))) * 20L;
        getServer().getScheduler().runTaskLater(this, () -> close(seen), ticks);
    }

    private void close(Set<Block> blocks) {
        for (Block block : blocks) {
            if (!block.getWorld().getNearbyEntities(block.getLocation().add(0.5, 0.5, 0.5), 0.5, 0.5, 0.5,
                    LivingEntity.class::isInstance).isEmpty()) {
                getServer().getScheduler().runTaskLater(this, () -> close(blocks), 10);
                return;
            }
        }
        for (Block block : blocks) {
            block.setBlockData(open.remove(block));
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_PISTON_EXTEND, 0.3f, 0.7f);
        }
    }

    /** The wall comes back at this place. */
    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        event.setCancelled(open.containsKey(event.getBlock()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (isPart(event.getBlock())) {
            parts.remove(nameOf(event.getBlock()));
            save();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPush(BlockPistonExtendEvent event) {
        event.setCancelled(event.getBlocks().stream().anyMatch(this::isPart));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPull(BlockPistonRetractEvent event) {
        event.setCancelled(event.getBlocks().stream().anyMatch(this::isPart));
    }
}
