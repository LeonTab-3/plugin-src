package com.leontab.nextplayer;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class NextPlayerPlugin extends JavaPlugin implements Listener {

    private record Before(Location place, GameMode mode) {
    }

    private final Map<UUID, String> last = new HashMap<>();
    private final Map<UUID, Before> before = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            goBack(player);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can watch others.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            player.sendMessage(goBack(player) ? ChatColor.GREEN + "You are back." : ChatColor.RED
                    + "You watch nobody.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        Player next = next(player);
        if (next == null) {
            player.sendMessage(ChatColor.RED + "There is nobody else to watch.");
            return true;
        }
        before.putIfAbsent(player.getUniqueId(), new Before(player.getLocation(), player.getGameMode()));
        last.put(player.getUniqueId(), next.getName());
        player.setGameMode(GameMode.SPECTATOR);
        player.teleport(next.getLocation());
        player.sendMessage(ChatColor.AQUA + "You are watching " + next.getName() + ".");
        return true;
    }

    /** The next one by name. After the last one it begins again. */
    private Player next(Player player) {
        TreeMap<String, Player> names = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Player other : getServer().getOnlinePlayers()) {
            if (!other.equals(player) && other.getGameMode() != GameMode.SPECTATOR
                    && !(other.isPermissionSet("nextplayer.hidden") && other.hasPermission("nextplayer.hidden"))) {
                names.put(other.getName(), other);
            }
        }
        if (names.isEmpty()) {
            return null;
        }
        String now = last.get(player.getUniqueId());
        Map.Entry<String, Player> next = now == null ? null : names.higherEntry(now);
        return next != null ? next.getValue() : names.firstEntry().getValue();
    }

    private boolean goBack(Player player) {
        last.remove(player.getUniqueId());
        Before old = before.remove(player.getUniqueId());
        if (old == null) {
            return false;
        }
        player.teleport(old.place);
        player.setGameMode(old.mode);
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        goBack(event.getPlayer());
    }
}
