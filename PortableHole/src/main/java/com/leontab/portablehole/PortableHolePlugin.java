package com.leontab.portablehole;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PortableHolePlugin extends JavaPlugin implements Listener {

    private SpecialItem hole;
    private Cooldown cooldown;
    private final Map<Block, BlockData> open = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("cooldown", 15));
        hole = new SpecialItem(this, "portablehole", Material.BLACK_DYE, "Portable hole", "Right-click a wall")
                .craftedFrom(1, " E ", "EWE", " E ", Map.of('E', Material.ENDER_PEARL, 'W', Material.BLACK_WOOL));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        close(List.copyOf(open.keySet()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return hole.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !hole.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (event.getBlockFace().getModY() != 0) {
            player.sendMessage(ChatColor.RED + "Click a wall, not the floor.");
        } else if (cooldown.use(player)) {
            List<Block> blocks = dig(player, event.getClickedBlock(), event.getBlockFace().getOppositeFace());
            int seconds = Math.max(1, Math.min(60, getConfig().getInt("seconds", 5)));
            getServer().getScheduler().runTaskLater(this, () -> close(blocks), seconds * 20L);
            player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0.6f);
        }
    }

    private boolean mayOpen(Player player, Block block) {
        Material type = block.getType();
        if (!type.isSolid() || type.getHardness() < 0 || open.containsKey(block)
                || block.getState() instanceof TileState) {
            return false;
        }
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    /** Opens the clicked block and the one below, or above when the player clicks the lowest row. */
    private List<Block> dig(Player player, Block wall, BlockFace way) {
        List<Block> blocks = new ArrayList<>();
        int depth = Math.max(1, Math.min(20, getConfig().getInt("depth", 6)));
        int other = wall.getY() > player.getLocation().getBlockY() ? -1 : 1;
        for (int row : new int[]{0, other}) {
            for (int step = 0; step < depth; step++) {
                Block block = wall.getRelative(way, step).getRelative(0, row, 0);
                if (!mayOpen(player, block)) {
                    break;
                }
                open.put(block, block.getBlockData());
                block.setType(Material.AIR, false);
                blocks.add(block);
            }
        }
        return blocks;
    }

    private void close(List<Block> blocks) {
        for (Block block : blocks) {
            BlockData before = open.remove(block);
            // Water that came in does not count, else the wall would be gone
            if (before != null && (block.getType().isAir() || block.isLiquid())) {
                block.setBlockData(before);
            }
        }
        for (Player player : getServer().getOnlinePlayers()) {
            Block feet = player.getLocation().getBlock();
            if (blocks.contains(feet) || blocks.contains(feet.getRelative(BlockFace.UP))) {
                Block free = feet;
                while (free.getY() < free.getWorld().getMaxHeight() - 2 && (free.getType().isSolid()
                        || free.getRelative(BlockFace.UP).getType().isSolid())) {
                    free = free.getRelative(BlockFace.UP);
                }
                Location place = player.getLocation();
                place.setY(free.getY());
                player.teleport(place);
            }
        }
    }
}
