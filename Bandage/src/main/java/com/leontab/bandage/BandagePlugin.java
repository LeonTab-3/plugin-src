package com.leontab.bandage;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BandagePlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Integer> left = new HashMap<>();
    private SpecialItem bandage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bandage = new SpecialItem(this, "bandage", Material.PAPER, "Bandage", "Right-click to heal slowly",
                "Do not get hit").craftedFrom(3, "   ", "PWP", "   ", Map.of('P', Material.PAPER, 'W',
                Material.WHITE_WOOL));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::heal, 20, 20);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bandage.give(sender, args);
    }

    private void heal() {
        for (UUID id : List.copyOf(left.keySet())) {
            Player player = Bukkit.getPlayer(id);
            double max = player == null ? 0 : player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            if (player == null || player.isDead() || player.getHealth() >= max) {
                left.remove(id);
                continue;
            }
            player.setHealth(Math.min(max, player.getHealth() + 1));
            left.merge(id, -1, Integer::sum);
            left.remove(id, 0);
        }
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || !bandage.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        if (left.containsKey(player.getUniqueId())
                || player.getHealth() >= player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()) {
            player.sendMessage(ChatColor.YELLOW + "You do not need another bandage now.");
            return;
        }
        event.getItem().setAmount(event.getItem().getAmount() - 1);
        left.put(player.getUniqueId(), Math.max(1, Math.min(100, getConfig().getInt("heals", 8))));
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 1, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (left.remove(event.getEntity().getUniqueId()) != null) {
            event.getEntity().sendMessage(ChatColor.RED + "The bandage is torn.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        left.remove(event.getPlayer().getUniqueId());
    }
}
