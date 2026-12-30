package com.leontab.timestone;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TimeStonePlugin extends JavaPlugin implements Listener {

    private record Moment(Location place, double health) {
    }

    private final Map<UUID, Deque<Moment>> past = new HashMap<>(); // One moment for every half second
    private SpecialItem stone;
    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("cooldown", 30));
        stone = new SpecialItem(this, "timestone", Material.CLOCK, "Time stone", "Right-click to go back in time")
                .craftedFrom(1, " A ", "ACA", " A ", Map.of('A', Material.AMETHYST_SHARD, 'C', Material.CLOCK));
        getServer().getPluginManager().registerEvents(this, this);
        int length = Math.max(1, Math.min(60, getConfig().getInt("seconds", 5))) * 2;
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                Deque<Moment> moments = past.computeIfAbsent(player.getUniqueId(), id -> new ArrayDeque<>());
                moments.addLast(new Moment(player.getLocation(), player.getHealth()));
                while (moments.size() > length) {
                    moments.removeFirst();
                }
            }
        }, 10, 10);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return stone.give(sender, args);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || !stone.is(event.getItem())
                || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Deque<Moment> moments = past.get(player.getUniqueId());
        if (moments != null && !moments.isEmpty() && cooldown.use(player)) {
            Moment moment = moments.getFirst();
            moments.clear();
            player.setFallDistance(0);
            player.teleport(moment.place);
            // Going back never kills or hurts
            player.setHealth(Math.min(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue(),
                    Math.max(player.getHealth(), moment.health)));
            player.playSound(player.getLocation(), Sound.BLOCK_BELL_RESONATE, 1, 1.5f);
        }
    }

    /** The time before a death or another world does not come back. */
    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        past.remove(event.getEntity().getUniqueId());
    }

    @EventHandler
    public void onWorld(PlayerChangedWorldEvent event) {
        past.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        past.remove(event.getPlayer().getUniqueId());
    }
}
