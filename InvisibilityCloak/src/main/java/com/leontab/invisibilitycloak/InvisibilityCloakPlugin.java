package com.leontab.invisibilitycloak;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class InvisibilityCloakPlugin extends JavaPlugin implements Listener {

    private final Set<UUID> hidden = new HashSet<>();
    private final Map<UUID, Long> lastHits = new HashMap<>();
    private SpecialItem cloak;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cloak = new SpecialItem(this, "cloak", Material.LEATHER_CHESTPLATE, "Invisibility cloak",
                "Wear it and sneak to vanish").craftedFrom(1, "M M", "MCM", "MMM", Map.of('M',
                Material.PHANTOM_MEMBRANE, 'C', Material.LEATHER_CHESTPLATE));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::update), 5, 5);
    }

    @Override
    public void onDisable() {
        Bukkit.getOnlinePlayers().forEach(this::show);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return cloak.give(sender, args);
    }

    boolean isHidden(Player player) {
        return hidden.contains(player.getUniqueId());
    }

    private void update(Player player) {
        long pause = Math.max(0, getConfig().getLong("visible-after-hit", 5)) * 1000;
        boolean wanted = player.isSneaking() && cloak.is(player.getInventory().getChestplate())
                && System.currentTimeMillis() - lastHits.getOrDefault(player.getUniqueId(), 0L) >= pause;
        if (!wanted) {
            show(player);
        } else {
            hidden.add(player.getUniqueId());
            // Every time, because new players may have joined
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.equals(player)) {
                    other.hidePlayer(this, player);
                }
            }
        }
    }

    private void show(Player player) {
        if (hidden.remove(player.getUniqueId())) {
            Bukkit.getOnlinePlayers().forEach(other -> other.showPlayer(this, player));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            lastHits.put(player.getUniqueId(), System.currentTimeMillis());
            show(player);
        }
    }

    /** Monsters do not find a hidden player either. */
    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player && isHidden(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        show(event.getPlayer());
        lastHits.remove(event.getPlayer().getUniqueId());
    }
}
