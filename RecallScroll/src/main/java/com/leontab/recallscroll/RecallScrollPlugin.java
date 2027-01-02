package com.leontab.recallscroll;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

public class RecallScrollPlugin extends JavaPlugin implements Listener {

    private SpecialItem scroll;
    private final Map<UUID, BukkitTask> reading = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        scroll = new SpecialItem(this, "recallscroll", Material.PAPER, "Recall scroll", "Takes you home once")
                .craftedFrom(3, "PPP", "PEP", "PPP", Map.of('P', Material.PAPER, 'E', Material.ENDER_PEARL));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return scroll.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        boolean isRightClick = event.getAction() == Action.RIGHT_CLICK_AIR
                || event.getAction() == Action.RIGHT_CLICK_BLOCK;
        if (!isRightClick || !scroll.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (reading.containsKey(player.getUniqueId())) {
            return;
        }
        int seconds = Math.max(0, Math.min(60, getConfig().getInt("seconds", 5)));
        player.sendMessage(ChatColor.LIGHT_PURPLE + "You read the scroll. Stand still for " + seconds + " seconds.");
        player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRIGGER, 0.3f, 1.5f);
        reading.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> finish(player),
                seconds * 20L));
    }

    private void finish(Player player) {
        reading.remove(player.getUniqueId());
        // The scroll may be somewhere else by now
        int slot = IntStream.range(0, player.getInventory().getSize())
                .filter(i -> scroll.is(player.getInventory().getItem(i))).findFirst().orElse(-1);
        if (slot < 0) {
            player.sendMessage(ChatColor.RED + "Where is your scroll?");
            return;
        }
        ItemStack rest = player.getInventory().getItem(slot).clone();
        rest.setAmount(rest.getAmount() - 1);
        player.getInventory().setItem(slot, rest.getAmount() > 0 ? rest : null);
        Location bed = player.getBedSpawnLocation();
        player.setFallDistance(0);
        player.teleport(bed != null ? bed : getServer().getWorlds().get(0).getSpawnLocation());
        player.sendMessage(ChatColor.GREEN + "Welcome home!");
    }

    private void stop(Player player) {
        BukkitTask task = reading.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            player.sendMessage(ChatColor.RED + "You were disturbed. The scroll is still there.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() != null && !event.getFrom().getBlock().equals(event.getTo().getBlock())) {
            stop(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            stop(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stop(event.getPlayer());
    }
}
