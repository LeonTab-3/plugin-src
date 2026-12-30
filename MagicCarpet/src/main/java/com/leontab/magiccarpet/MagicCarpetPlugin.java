package com.leontab.magiccarpet;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The carpet is only shown and carried by real glass, which disappears behind the player. */
public class MagicCarpetPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Set<Block>> carpets = new HashMap<>();
    private SpecialItem item;

    @Override
    public void onEnable() {
        item = new SpecialItem(this, "magiccarpet", Material.WHITE_CARPET, "Magic carpet", "Right-click to fly")
                .craftedFrom(1, "FFF", "CCC", "PPP", Map.of('F', Material.FEATHER, 'C', Material.WHITE_CARPET, 'P',
                        Material.ENDER_PEARL));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        carpets.values().forEach(this::clear);
        carpets.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return item.give(sender, args);
    }

    private void clear(Set<Block> blocks) {
        for (Block block : blocks) {
            if (block.getType() == Material.PURPLE_STAINED_GLASS) {
                block.setType(Material.AIR, false);
            }
        }
        blocks.clear();
    }

    private void stop(Player player) {
        Set<Block> blocks = carpets.remove(player.getUniqueId());
        if (blocks != null) {
            clear(blocks);
            player.setFallDistance(0);
        }
    }

    /** Moves the 3x3 blocks to the player. Only air is replaced, so nothing can be destroyed. */
    private void lay(Player player, Location place, int down) {
        Set<Block> blocks = carpets.get(player.getUniqueId());
        Block middle = place.getBlock().getRelative(0, -down, 0);
        Set<Block> wanted = new HashSet<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Block block = middle.getRelative(x, 0, z);
                if (block.getY() >= block.getWorld().getMinHeight() && block.getY() < block.getWorld().getMaxHeight()
                        && (block.getType().isAir() || blocks.contains(block))) {
                    wanted.add(block);
                }
            }
        }
        blocks.removeAll(wanted);
        clear(blocks);
        for (Block block : wanted) {
            block.setType(Material.PURPLE_STAINED_GLASS, false);
            blocks.add(block);
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!item.is(event.getItem()) || event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        event.setCancelled(true);
        if (carpets.containsKey(player.getUniqueId())) {
            stop(player);
        } else {
            carpets.put(player.getUniqueId(), new HashSet<>());
            lay(player, player.getLocation(), 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (carpets.containsKey(player.getUniqueId()) && event.getTo() != null) {
            lay(player, event.getTo(), player.isSneaking() ? 2 : 1);
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (event.isSneaking() && carpets.containsKey(event.getPlayer().getUniqueId())) {
            lay(event.getPlayer(), event.getPlayer().getLocation(), 2);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (carpets.values().stream().anyMatch(blocks -> blocks.contains(event.getBlock()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        stop(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        stop(event.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stop(event.getPlayer());
    }
}
