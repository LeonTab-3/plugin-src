package com.leontab.lightningglass;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;

public class LightningGlassPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLightning(LightningStrikeEvent event) {
        strike(event.getLightning().getLocation().getBlock());
    }

    void strike(Block place) {
        int radius = Math.max(0, Math.min(5, getConfig().getInt("radius", 2)));
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) {
                    continue;
                }
                for (int y = 0; y >= -2; y--) {
                    if (place.getY() + y >= place.getWorld().getMinHeight()) {
                        change(place.getRelative(x, y, z));
                    }
                }
            }
        }
        if (place.getRelative(BlockFace.DOWN).getType() == Material.GOLD_BLOCK) {
            for (Entity entity : place.getWorld().getNearbyEntities(place.getLocation(), 4, 4, 4)) {
                if (entity instanceof Player player && player.isSneaking()) {
                    charge(player);
                }
            }
        }
    }

    private static void change(Block block) {
        Material type = block.getType();
        if (type == Material.SAND || type == Material.RED_SAND) {
            block.setType(type == Material.SAND ? Material.GLASS : Material.ORANGE_STAINED_GLASS);
        } else if (type == Material.EXPOSED_COPPER || type == Material.WEATHERED_COPPER
                || type == Material.OXIDIZED_COPPER) {
            block.setType(Material.COPPER_BLOCK);
        }
    }

    private static void charge(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getItemMeta() instanceof Damageable damage && damage.getDamage() > 0) {
            damage.setDamage(0);
            item.setItemMeta(damage);
            player.getInventory().setItemInMainHand(item);
            player.sendMessage(ChatColor.AQUA + "The lightning has repaired your item.");
        }
    }
}
