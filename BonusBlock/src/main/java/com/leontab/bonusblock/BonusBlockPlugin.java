package com.leontab.bonusblock;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class BonusBlockPlugin extends JavaPlugin implements Listener {

    private final List<Material> blocks = new ArrayList<>();
    private final Set<Location> placed = new HashSet<>();
    private Material now;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String name : getConfig().getStringList("blocks")) {
            Material block = Material.matchMaterial(name);
            if (block != null && block.isBlock() && !block.isAir()) {
                blocks.add(block);
            } else {
                getLogger().warning("The block \"" + name + "\" in the config.yml is wrong.");
            }
        }
        if (blocks.isEmpty()) {
            blocks.add(Material.STONE);
        }
        getServer().getPluginManager().registerEvents(this, this);
        choose(blocks.get(ThreadLocalRandom.current().nextInt(blocks.size())));
        long time = Math.max(1, getConfig().getInt("minutes", 60)) * 1200L;
        getServer().getScheduler().runTaskTimer(this, () -> {
            placed.clear();
            choose(blocks.get(ThreadLocalRandom.current().nextInt(blocks.size())));
        }, time, time);
    }

    void choose(Material block) {
        now = block;
        getServer().broadcastMessage(ChatColor.GOLD + "The new bonus block is " + name() + "!");
    }

    private String name() {
        return now.getKey().getKey().replace('_', ' ');
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() == now) {
            placed.add(event.getBlock().getLocation());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        if (block.getType() == now && player.getGameMode() == GameMode.SURVIVAL && !placed.remove(block.getLocation())
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("chance", 5)) {
            block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.DIAMOND));
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
            player.sendMessage(ChatColor.AQUA + "A diamond was inside!");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Dig " + name() + " to find diamonds.");
        return true;
    }
}
