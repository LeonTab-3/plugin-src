package com.leontab.dimensionlock;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class DimensionLockPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 2) {
            return false;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        String name = args[1].toLowerCase(Locale.ROOT);
        if (!List.of("open", "close").contains(action) || !List.of("nether", "end").contains(name)) {
            return false;
        }
        boolean close = action.equals("close");
        if (getConfig().getBoolean(name + "-closed") == close) {
            sender.sendMessage(ChatColor.RED + "It already is " + (close ? "closed." : "open."));
            return true;
        }
        getConfig().set(name + "-closed", close);
        saveConfig();
        Bukkit.broadcastMessage((close ? ChatColor.RED : ChatColor.GREEN) + "The "
                + (name.equals("end") ? "End" : "Nether") + (close ? " is closed." : " is open!"));
        return true;
    }

    boolean isClosed(World world) {
        return switch (world.getEnvironment()) {
            case NETHER -> getConfig().getBoolean("nether-closed");
            case THE_END -> getConfig().getBoolean("end-closed");
            default -> false;
        };
    }

    // Portals are teleports too
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (to != null && to.getWorld() != null && !to.getWorld().equals(event.getFrom().getWorld())
                && isClosed(to.getWorld()) && !player.hasPermission("dimensionlock.bypass")) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "This dimension is still closed.");
        }
    }
}
