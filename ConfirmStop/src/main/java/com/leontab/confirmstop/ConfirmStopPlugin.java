package com.leontab.confirmstop;

import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ConfirmStopPlugin extends JavaPlugin implements Listener {

    private record Try(String line, long time) {
    }

    private final Map<String, Try> tries = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns true if this is the second time, or if nobody has to ask. */
    boolean mayRun(String who, String line, long now) {
        String clean = line.trim().replaceFirst("^/", "").toLowerCase(Locale.ROOT);
        String name = clean.split(" ")[0];
        name = name.substring(name.indexOf(':') + 1);
        if (!getConfig().getStringList("commands").contains(name)) {
            return true;
        }
        long limit = Math.max(2, Math.min(120, getConfig().getInt("seconds", 10))) * 1000L;
        Try last = tries.remove(who);
        if (last != null && last.line.equals(clean) && now - last.time <= limit) {
            return true;
        }
        tries.put(who, new Try(clean, now));
        return false;
    }

    private String text(String line) {
        return ChatColor.GOLD + "Are you sure? Send " + line.trim() + " again within "
                + Math.max(2, Math.min(120, getConfig().getInt("seconds", 10))) + " seconds.";
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        // Who may not use it gets the normal message
        if (event.getPlayer().isOp() && !mayRun(event.getPlayer().getUniqueId().toString(), event.getMessage(),
                System.currentTimeMillis())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(text(event.getMessage()));
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onConsole(ServerCommandEvent event) {
        if (getConfig().getBoolean("console", false) && event.getSender() instanceof ConsoleCommandSender
                && !mayRun("console", event.getCommand(), System.currentTimeMillis())) {
            event.setCancelled(true);
            event.getSender().sendMessage(text(event.getCommand()));
        }
    }
}
