package com.leontab.vanish;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class VanishPlugin extends JavaPlugin implements Listener {

    // Other plugins look for this name, for example Killmessage
    private static final String METADATA = "vanished";

    // Stored on the player, so that an invisible player is still invisible after rejoining
    private NamespacedKey vanishedKey;

    @Override
    public void onEnable() {
        vanishedKey = new NamespacedKey(this, "vanished");
        getServer().getPluginManager().registerEvents(this, this);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isVanished(player)) {
                hide(player);
            }
        }
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isVanished(player)) {
                show(player);
            }
        }
    }

    boolean isVanished(Player player) {
        return player.getPersistentDataContainer().has(vanishedKey, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can vanish.");
            return true;
        }
        if (isVanished(player)) {
            player.getPersistentDataContainer().remove(vanishedKey);
            show(player);
            player.sendMessage(ChatColor.YELLOW + "Everyone can see you again.");
        } else {
            player.getPersistentDataContainer().set(vanishedKey, PersistentDataType.BYTE, (byte) 1);
            hide(player);
            player.sendMessage(ChatColor.GREEN + "You are now invisible.");
        }
        return true;
    }

    private void hide(Player vanished) {
        vanished.setMetadata(METADATA, new FixedMetadataValue(this, true));
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            hideFrom(viewer, vanished);
        }
    }

    private void hideFrom(Player viewer, Player vanished) {
        if (!viewer.equals(vanished) && !viewer.hasPermission("vanish.see")) {
            viewer.hidePlayer(this, vanished);
        }
    }

    private void show(Player player) {
        player.removeMetadata(METADATA, this);
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.showPlayer(this, player);
        }
    }

    // HIGHEST, so that no other plugin sets a join message after this
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isVanished(player)) {
                hideFrom(joined, player);
            }
        }
        if (isVanished(joined)) {
            hide(joined);
            event.setJoinMessage(null);
            joined.sendMessage(ChatColor.GREEN + "You are still invisible.");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        if (isVanished(event.getPlayer())) {
            event.setQuitMessage(null);
            event.getPlayer().removeMetadata(METADATA, this);
        }
    }

    // Items that disappear and staring monsters would give an invisible player away
    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && isVanished(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player && isVanished(player)) {
            event.setCancelled(true);
        }
    }
}
