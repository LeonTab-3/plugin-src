package com.leontab.warpsigns;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Sign;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WarpSignsPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Location> targets = new HashMap<>();
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "target");
        getServer().getPluginManager().registerEvents(this, this);
    }

    static String write(Location location) {
        return location.getX() + ";" + location.getY() + ";" + location.getZ() + ";" + location.getYaw() + ";"
                + location.getPitch() + ";" + location.getWorld().getName();
    }

    static Location read(String text) {
        String[] parts = text.split(";", 6);
        World world = Bukkit.getWorld(parts[5]);
        return world == null ? null : new Location(world, Double.parseDouble(parts[0]), Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]), Float.parseFloat(parts[3]), Float.parseFloat(parts[4]));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            targets.put(player.getUniqueId(), player.getLocation());
            player.sendMessage(ChatColor.GREEN + "Now place a sign with [warp] in the first line.");
        } else {
            sender.sendMessage("Only players stand somewhere.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onWrite(SignChangeEvent event) {
        Player player = event.getPlayer();
        if (!"[warp]".equalsIgnoreCase(event.getLine(0))) {
            return;
        }
        Location target = targets.get(player.getUniqueId());
        if (!player.hasPermission("warpsigns.create") || target == null) {
            event.setLine(0, "");
            player.sendMessage(ChatColor.RED + (target == null ? "Stand at the target and use /warpsign first."
                    : "Only the team can do this."));
            return;
        }
        event.setLine(0, ChatColor.DARK_BLUE + "[Warp]");
        // The sign only exists after the event
        getServer().getScheduler().runTask(this, () -> {
            if (event.getBlock().getState() instanceof Sign sign) {
                sign.getPersistentDataContainer().set(key, PersistentDataType.STRING, write(target));
                sign.update();
                player.sendMessage(ChatColor.GREEN + "The sign works now.");
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !(event.getClickedBlock().getState() instanceof Sign sign)) {
            return;
        }
        String text = sign.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (text != null) {
            // Otherwise 1.20 opens the text of the sign
            event.setCancelled(true);
            Location target = read(text);
            if (target == null) {
                event.getPlayer().sendMessage(ChatColor.RED + "This world does not exist anymore.");
            } else {
                event.getPlayer().teleport(target);
                event.getPlayer().playSound(target, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        targets.remove(event.getPlayer().getUniqueId());
    }
}
