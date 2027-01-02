package com.leontab.ropebridge;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RopeBridgePlugin extends JavaPlugin implements Listener {

    private static final Material PLANK = Material.OAK_SLAB;

    private final Map<UUID, Block> starts = new HashMap<>();
    private SpecialItem rope;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        rope = new SpecialItem(this, "ropebridge", Material.LEAD, "Bridge rope", "Right-click both sides")
                .craftedFrom(1, "STS", "TTT", "STS", Map.of('S', Material.STICK, 'T', Material.STRING));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return rope.give(sender, args);
    }

    /** All blocks between the two, without them. The middle hangs down a little. */
    static List<Block> path(Block start, Block end) {
        int x = end.getX() - start.getX();
        int y = end.getY() - start.getY();
        int z = end.getZ() - start.getZ();
        int steps = Math.max(Math.abs(x), Math.abs(z));
        double sag = Math.min(3, steps / 8.0);
        List<Block> path = new ArrayList<>();
        for (int step = 1; step < steps; step++) {
            double part = step / (double) steps;
            path.add(start.getRelative((int) Math.round(x * part),
                    (int) Math.round(y * part - 4 * sag * part * (1 - part)), (int) Math.round(z * part)));
        }
        return path;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || !rope.is(event.getItem())
                || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        Block start = event.getHand() == EquipmentSlot.HAND ? starts.remove(player.getUniqueId()) : null;
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (start == null || !start.getWorld().equals(player.getWorld())) {
            starts.put(player.getUniqueId(), event.getClickedBlock());
            player.sendMessage(ChatColor.YELLOW + "Now right-click the other side.");
        } else {
            build(player, start, event.getClickedBlock());
        }
    }

    private void build(Player player, Block start, Block end) {
        List<Block> path = path(start, end);
        int longest = Math.max(2, Math.min(200, getConfig().getInt("max-length", 40)));
        int width = path.size() + 1;
        if (path.isEmpty() || width > longest || Math.abs(end.getY() - start.getY()) > width / 2) {
            player.sendMessage(ChatColor.RED + (width > longest ? "The rope is only " + longest + " blocks long."
                    : "This is too close together or too steep."));
            return;
        }
        List<Block> free = path.stream().filter(block -> block.getType().isAir()).toList();
        boolean isCreative = player.getGameMode() == GameMode.CREATIVE;
        if (!isCreative && !player.getInventory().containsAtLeast(new ItemStack(PLANK), Math.max(1, free.size()))) {
            player.sendMessage(ChatColor.RED + "You need " + free.size() + " oak slabs.");
            return;
        }
        int built = 0;
        for (Block block : free) {
            BlockState before = block.getState();
            block.setType(PLANK);
            // Asks the plugins that protect land
            BlockPlaceEvent check = new BlockPlaceEvent(block, before, start, new ItemStack(PLANK), player, true,
                    EquipmentSlot.HAND);
            getServer().getPluginManager().callEvent(check);
            if (check.isCancelled() || !check.canBuild()) {
                before.update(true, false);
                continue;
            }
            built++;
            if (!isCreative) {
                player.getInventory().removeItem(new ItemStack(PLANK));
            }
        }
        player.sendMessage(ChatColor.GREEN + "The bridge is ready. It has " + built + " blocks.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        starts.remove(event.getPlayer().getUniqueId());
    }
}
