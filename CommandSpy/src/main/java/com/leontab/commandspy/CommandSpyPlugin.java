package com.leontab.commandspy;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class CommandSpyPlugin extends JavaPlugin implements Listener {

    private final Set<String> hidden = new HashSet<>();
    private NamespacedKey onKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        onKey = new NamespacedKey(this, "on");
        getConfig().getStringList("hidden-commands").forEach(name -> hidden.add(name.toLowerCase(Locale.ROOT)));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The console already shows all commands.");
            return true;
        }
        if (player.getPersistentDataContainer().has(onKey, PersistentDataType.BYTE)) {
            player.getPersistentDataContainer().remove(onKey);
            player.sendMessage(ChatColor.YELLOW + "You do not see the commands of others anymore.");
        } else {
            player.getPersistentDataContainer().set(onKey, PersistentDataType.BYTE, (byte) 1);
            player.sendMessage(ChatColor.GREEN + "You see the commands of others now.");
        }
        return true;
    }

    /** "/minecraft:tell Steve hi" becomes "tell". */
    static String nameOf(String message) {
        String name = message.substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
        return name.substring(name.indexOf(':') + 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (hidden.contains(nameOf(event.getMessage())) || player.hasPermission("commandspy.hidden")) {
            return;
        }
        for (Player member : Bukkit.getOnlinePlayers()) {
            if (!member.equals(player) && member.hasPermission("commandspy.use")
                    && member.getPersistentDataContainer().has(onKey, PersistentDataType.BYTE)) {
                member.sendMessage(ChatColor.GRAY + player.getName() + ": " + event.getMessage());
            }
        }
    }
}
