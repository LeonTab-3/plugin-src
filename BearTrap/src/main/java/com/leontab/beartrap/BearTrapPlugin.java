package com.leontab.beartrap;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BearTrapPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Long> stuck = new HashMap<>(); // Until when
    private SpecialItem trap;
    private DataFile data; // "<world>,<x>,<y>,<z>" with the uuid of the owner

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "traps.yml");
        trap = new SpecialItem(this, "beartrap", Material.HEAVY_WEIGHTED_PRESSURE_PLATE, "Bear trap",
                "Holds who steps on it").craftedFrom(1, "I I", " P ", "I I", Map.of('I', Material.IRON_INGOT, 'P',
                Material.HEAVY_WEIGHTED_PRESSURE_PLATE));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return trap.give(sender, args);
    }

    private static String nameOf(Block block) {
        return block.getWorld().getUID() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }

    private String ownerOf(Block block) {
        return block.getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE ? data.yaml.getString(nameOf(block)) : null;
    }

    private void remember(Block block, String owner) {
        data.yaml.set(nameOf(block), owner);
        data.save();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (trap.is(event.getItemInHand())) {
            remember(event.getBlock(), event.getPlayer().getUniqueId().toString());
        } else if (data.yaml.contains(nameOf(event.getBlock()))) {
            remember(event.getBlock(), null);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (ownerOf(event.getBlock()) != null) {
            remember(event.getBlock(), null);
            event.setDropItems(false);
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), trap.create(1));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onStep(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL && event.getClickedBlock() != null
                && snap(event.getClickedBlock(), event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobStep(EntityInteractEvent event) {
        if (event.getEntity() instanceof LivingEntity mob && snap(event.getBlock(), mob)) {
            event.setCancelled(true);
        }
    }

    /** Returns true if the trap closed. The step has to be cancelled then, or the server puts the plate back. */
    boolean snap(Block block, LivingEntity victim) {
        String owner = ownerOf(block);
        if (owner == null || owner.equals(victim.getUniqueId().toString())) {
            return false;
        }
        remember(block, null);
        block.setType(Material.AIR);
        int seconds = Math.max(1, Math.min(60, getConfig().getInt("seconds", 6)));
        victim.damage(Math.max(0, getConfig().getDouble("damage", 4)));
        victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, seconds * 20, 6));
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_ANVIL_LAND, 1, 1.5f);
        if (victim instanceof Player) {
            // Slowness does not stop jumping
            stuck.put(victim.getUniqueId(), System.currentTimeMillis() + seconds * 1000L);
            victim.sendMessage(ChatColor.RED + "You stepped into a bear trap!");
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Long until = stuck.get(event.getPlayer().getUniqueId());
        if (until == null || event.getTo() == null) {
            return;
        }
        if (System.currentTimeMillis() >= until) {
            stuck.remove(event.getPlayer().getUniqueId());
        } else if (event.getFrom().getX() != event.getTo().getX() || event.getFrom().getZ() != event.getTo().getZ()) {
            Location stay = event.getFrom().clone();
            stay.setY(Math.min(event.getFrom().getY(), event.getTo().getY()));
            stay.setYaw(event.getTo().getYaw());
            stay.setPitch(event.getTo().getPitch());
            event.setTo(stay);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        stuck.remove(event.getEntity().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stuck.remove(event.getPlayer().getUniqueId());
    }
}
