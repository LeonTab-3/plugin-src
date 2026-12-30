package com.leontab.opguard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.TreeSet;

public class OpGuardPlugin extends JavaPlugin implements Listener {

    private final Set<String> allowed = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        allowed.addAll(getConfig().getStringList("operators"));
        if (getConfig().getBoolean("enabled")) {
            getServer().getPluginManager().registerEvents(this, this);
            getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check), 20, 20);
        }
    }

    private void check(Player player) {
        if (player.isOp() && !allowed.contains(player.getName())) {
            player.setOp(false);
            getLogger().warning(player.getName() + " was operator but is not on the list.");
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (other.isOp()) {
                    other.sendMessage(ChatColor.RED + player.getName() + " was operator but is not on the list.");
                }
            }
        }
    }

    // Not only every second, because one command is enough to do damage
    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        check(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        check(event.getPlayer());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(getConfig().getBoolean("enabled")
                ? ChatColor.YELLOW + "Operators can be: " + String.join(", ", allowed)
                : ChatColor.RED + "OpGuard is off. Turn it on in the config.yml.");
        return true;
    }
}
