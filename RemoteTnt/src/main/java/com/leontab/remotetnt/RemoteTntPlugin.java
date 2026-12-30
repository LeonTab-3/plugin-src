package com.leontab.remotetnt;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RemoteTntPlugin extends JavaPlugin implements Listener {

    private static final int MOST = 20;

    private SpecialItem detonator;
    final Map<UUID, Set<Block>> marked = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        detonator = new SpecialItem(this, "detonator", Material.TRIPWIRE_HOOK, "Detonator", "Click TNT to connect it",
                "Click the air to let it go off").craftedFrom(1, " B ", "IRI", "III", Map.of('B', Material.STONE_BUTTON,
                'I', Material.IRON_INGOT, 'R', Material.REDSTONE_TORCH));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return detonator.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !detonator.is(event.getItem())) {
            return;
        }
        Player player = event.getPlayer();
        Set<Block> blocks = marked.computeIfAbsent(player.getUniqueId(), id -> new LinkedHashSet<>());
        boolean isOnBlock = event.getAction() == Action.RIGHT_CLICK_BLOCK;
        if (!isOnBlock && event.getAction() != Action.RIGHT_CLICK_AIR) {
            return;
        }
        event.setCancelled(true);
        if (isOnBlock && event.getClickedBlock().getType() == Material.TNT) {
            if (blocks.size() >= MOST) {
                player.sendMessage(ChatColor.RED + "More than " + MOST + " blocks are too much.");
            } else if (blocks.add(event.getClickedBlock())) {
                player.sendMessage(ChatColor.YELLOW + "Connected: " + blocks.size());
            }
        } else if (player.isSneaking()) {
            blocks.clear();
            player.sendMessage(ChatColor.YELLOW + "The detonator is empty.");
        } else {
            explode(player, blocks);
        }
    }

    private void explode(Player player, Set<Block> blocks) {
        double range = Math.max(1, getConfig().getDouble("range", 100));
        int count = 0;
        for (Block block : List.copyOf(blocks)) {
            Location place = block.getLocation();
            if (!place.getWorld().equals(player.getWorld())
                    || place.distanceSquared(player.getLocation()) > range * range) {
                continue;
            }
            blocks.remove(block);
            // Somebody may have taken it away, and nobody blows up protected land
            if (block.getType() == Material.TNT && mayBreak(player, block)) {
                block.setType(Material.AIR);
                Location middle = new Location(place.getWorld(), place.getX() + 0.5, place.getY(), place.getZ() + 0.5);
                // One after another looks better and is easier for the server
                getServer().getScheduler().runTaskLater(this,
                        () -> middle.getWorld().spawn(middle, TNTPrimed.class).setFuseTicks(10), 1 + count * 2L);
                count++;
            }
        }
        player.sendMessage(count > 0 ? ChatColor.RED + "Boom! " + count + " blocks go off."
                : ChatColor.RED + "There is no connected TNT near you.");
        player.playSound(player.getLocation(), Sound.BLOCK_STONE_BUTTON_CLICK_ON, 1, 1);
    }

    private boolean mayBreak(Player player, Block block) {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        marked.remove(event.getPlayer().getUniqueId());
    }
}
