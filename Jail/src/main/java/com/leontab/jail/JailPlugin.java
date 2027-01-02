package com.leontab.jail;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Only the time that a player is online counts. */
public class JailPlugin extends JavaPlugin implements Listener {

    private static final int SAVE_SECONDS = 30;

    private DataFile data; // "jail" and "prisoners.<uuid>.left" and ".back"
    private Location jail;
    private double radius;
    private int seconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, getConfig().getDouble("radius", 5));
        data = new DataFile(this, "jail.yml");
        // The worlds of other plugins are only loaded after all plugins have started
        // and a place in a world that is not there yet is lost when the file is read
        getServer().getScheduler().runTask(this, () -> {
            data = new DataFile(this, "jail.yml");
            jail = data.yaml.getLocation("jail");
        });
        getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        if (data != null) {
            data.save();
        }
    }

    private static String pathOf(Player player) {
        return "prisoners." + player.getUniqueId();
    }

    boolean isJailed(Player player) {
        return data.yaml.contains(pathOf(player));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("jail") && args.length == 1 && args[0].equalsIgnoreCase("set")) {
            if (sender instanceof Player player) {
                jail = player.getLocation();
                data.yaml.set("jail", jail);
                data.save();
                player.sendMessage(ChatColor.GREEN + "The jail is here now.");
            } else {
                sender.sendMessage("Only players can set the jail, because it needs a place.");
            }
            return true;
        }
        boolean isRelease = command.getName().equals("unjail");
        if (args.length != (isRelease ? 1 : 2)) {
            return false;
        }
        Player player = Bukkit.getPlayerExact(args[0]);
        if (player == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (isRelease) {
            if (isJailed(player)) {
                release(player);
                sender.sendMessage(ChatColor.GREEN + player.getName() + " is free.");
            } else {
                sender.sendMessage(ChatColor.RED + player.getName() + " is not in the jail.");
            }
        } else {
            jail(sender, player, Times.parse(args[1]));
        }
        return true;
    }

    private void jail(CommandSender sender, Player player, long millis) {
        if (millis == 0) {
            sender.sendMessage(ChatColor.RED + "Write the time like 30s, 10m or 2h.");
        } else if (jail == null || !jail.isWorldLoaded()) {
            sender.sendMessage(ChatColor.RED + "Set the place first with /jail set.");
        } else if (player.hasPermission("jail.exempt")) {
            sender.sendMessage(ChatColor.RED + player.getName() + " cannot be jailed.");
        } else {
            if (!isJailed(player)) {
                data.yaml.set(pathOf(player) + ".back", player.getLocation());
            }
            data.yaml.set(pathOf(player) + ".left", Math.max(1, millis / 1000));
            data.save();
            player.leaveVehicle();
            player.teleport(jail);
            player.sendMessage(ChatColor.RED + "You are in jail for " + Times.format(millis) + ".");
            sender.sendMessage(ChatColor.GREEN + player.getName() + " is in jail.");
        }
    }

    private void release(Player player) {
        Location back = data.yaml.getLocation(pathOf(player) + ".back");
        data.yaml.set(pathOf(player), null);
        data.save();
        if (back != null && back.isWorldLoaded()) {
            player.teleport(back);
        }
        player.sendMessage(ChatColor.GREEN + "You are free again.");
    }

    private void countDown() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isJailed(player) || player.isDead()) {
                continue;
            }
            int left = data.yaml.getInt(pathOf(player) + ".left") - 1;
            data.yaml.set(pathOf(player) + ".left", left);
            if (left <= 0) {
                release(player);
            } else if (jail != null && jail.isWorldLoaded() && !isInside(player.getLocation())) {
                player.leaveVehicle();
                player.teleport(jail);
            }
        }
        if (++seconds % SAVE_SECONDS == 0 && data.yaml.contains("prisoners")) {
            data.save();
        }
    }

    private boolean isInside(Location place) {
        return jail.getWorld().equals(place.getWorld()) && jail.distanceSquared(place) <= radius * radius;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (isJailed(event.getPlayer()) && jail != null && jail.isWorldLoaded()) {
            event.setRespawnLocation(jail);
        }
    }

    private void forbid(Player player, Cancellable event) {
        if (isJailed(player)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Not in the jail. "
                    + Times.format(data.yaml.getInt(pathOf(player) + ".left") * 1000L) + " left.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        forbid(event.getPlayer(), event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        forbid(event.getPlayer(), event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        forbid(event.getPlayer(), event);
    }
}
