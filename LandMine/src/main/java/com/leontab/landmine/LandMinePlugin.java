package com.leontab.landmine;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;

public class LandMinePlugin extends JavaPlugin implements Listener {

    private SpecialItem mine;
    private DataFile data; // "<world>,<x>,<y>,<z>" with the uuid of the owner

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "mines.yml");
        mine = new SpecialItem(this, "landmine", Material.STONE_PRESSURE_PLATE, "Land mine", "Explodes under others")
                .craftedFrom(2, " P ", " T ", " I ", Map.of('P', Material.STONE_PRESSURE_PLATE, 'T', Material.TNT, 'I',
                        Material.IRON_INGOT));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return mine.give(sender, args);
    }

    private static String nameOf(Block block) {
        return block.getWorld().getUID() + "," + block.getX() + "," + block.getY() + "," + block.getZ();
    }

    private void forget(Block block) {
        data.yaml.set(nameOf(block), null);
        data.save();
    }

    private String ownerOf(Block block) {
        return block.getType() == Material.STONE_PRESSURE_PLATE ? data.yaml.getString(nameOf(block)) : null;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (mine.is(event.getItemInHand())) {
            data.yaml.set(nameOf(event.getBlock()), event.getPlayer().getUniqueId().toString());
            data.save();
        } else if (data.yaml.contains(nameOf(event.getBlock()))) {
            // An old mine was destroyed in a way without an event
            forget(event.getBlock());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        String owner = ownerOf(block);
        if (owner == null) {
            return;
        }
        if (owner.equals(event.getPlayer().getUniqueId().toString())) {
            event.setDropItems(false);
            block.getWorld().dropItemNaturally(block.getLocation(), mine.create(1));
            forget(block);
        } else {
            event.setCancelled(true);
            explode(block, owner);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onStep(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() == Action.PHYSICAL && block != null && isDangerous(block, event.getPlayer())) {
            event.setCancelled(true); // Otherwise the server puts the plate back
            explode(block, ownerOf(block));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMobStep(EntityInteractEvent event) {
        if (event.getEntity() instanceof LivingEntity && isDangerous(event.getBlock(), event.getEntity())) {
            event.setCancelled(true);
            explode(event.getBlock(), ownerOf(event.getBlock()));
        }
    }

    boolean isDangerous(Block block, Entity entity) {
        String owner = ownerOf(block);
        return owner != null && !owner.equals(entity.getUniqueId().toString());
    }

    private void explode(Block block, String owner) {
        forget(block);
        block.setType(Material.AIR);
        float power = (float) Math.max(0, Math.min(10, getConfig().getDouble("power", 3)));
        block.getWorld().createExplosion(block.getLocation().add(0.5, 0.2, 0.5), power, false,
                getConfig().getBoolean("break-blocks", false), Bukkit.getPlayer(UUID.fromString(owner)));
    }
}
