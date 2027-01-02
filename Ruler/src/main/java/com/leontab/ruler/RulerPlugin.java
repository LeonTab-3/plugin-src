package com.leontab.ruler;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class RulerPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Block> starts = new HashMap<>();
    private SpecialItem ruler;

    @Override
    public void onEnable() {
        ruler = new SpecialItem(this, "ruler", Material.STICK, "Ruler", "Right-click two blocks")
                .craftedFrom(1, "  P", " S ", "P  ", Map.of('P', Material.PAPER, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return ruler.give(sender, args);
    }

    static String measure(Block one, Block two) {
        int width = Math.abs(one.getX() - two.getX()) + 1;
        int height = Math.abs(one.getY() - two.getY()) + 1;
        int depth = Math.abs(one.getZ() - two.getZ()) + 1;
        double way = Math.sqrt(Math.pow(width - 1, 2) + Math.pow(height - 1, 2) + Math.pow(depth - 1, 2));
        return width + " x " + height + " x " + depth + " blocks, " + (long) width * height * depth
                + " in all. The straight way is " + String.format(Locale.ROOT, "%.1f", way) + " blocks long.";
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !ruler.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        Block start = starts.remove(player.getUniqueId());
        if (start == null || !start.getWorld().equals(player.getWorld())) {
            starts.put(player.getUniqueId(), event.getClickedBlock());
            player.sendMessage(ChatColor.YELLOW + "Now right-click the other block.");
        } else {
            player.sendMessage(ChatColor.GREEN + measure(start, event.getClickedBlock()));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        starts.remove(event.getPlayer().getUniqueId());
    }
}
