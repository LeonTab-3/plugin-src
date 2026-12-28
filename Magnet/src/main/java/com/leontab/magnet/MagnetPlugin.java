package com.leontab.magnet;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.List;

public class MagnetPlugin extends JavaPlugin implements Listener {

    private NamespacedKey magnetKey;
    private double range;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        magnetKey = new NamespacedKey(this, "magnet");
        range = Math.max(1, Math.min(32, getConfig().getDouble("range", 7)));
        ShapedRecipe recipe = new ShapedRecipe(magnetKey, createMagnet());
        recipe.shape("R R", "I I", "III");
        recipe.setIngredient('R', Material.REDSTONE);
        recipe.setIngredient('I', Material.IRON_INGOT);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::pullItems, 5, 5);
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(magnetKey);
    }

    ItemStack createMagnet() {
        ItemStack magnet = new ItemStack(Material.LODESTONE);
        ItemMeta meta = magnet.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Magnet");
        meta.setLore(List.of(ChatColor.GRAY + "Hold it in one of your hands", ChatColor.GRAY + "to pull items to you"));
        meta.getPersistentDataContainer().set(magnetKey, PersistentDataType.BYTE, (byte) 1);
        magnet.setItemMeta(meta);
        return magnet;
    }

    private boolean isMagnet(ItemStack item) {
        return item != null && item.getType() == Material.LODESTONE && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(magnetKey, PersistentDataType.BYTE);
    }

    private void pullItems() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isDead() || player.getGameMode() == GameMode.SPECTATOR
                    || !isMagnet(player.getInventory().getItemInMainHand())
                    && !isMagnet(player.getInventory().getItemInOffHand())) {
                continue;
            }
            Location goal = player.getLocation().add(0, 0.5, 0);
            for (Entity entity : player.getWorld().getNearbyEntities(goal, range, range, range)) {
                // Items that nobody can pick up yet were just thrown away, so they stay. Others belong to somebody.
                if (entity instanceof Item item && item.getPickupDelay() <= 0
                        && (item.getOwner() == null || item.getOwner().equals(player.getUniqueId()))) {
                    Vector way = goal.toVector().subtract(item.getLocation().toVector());
                    if (way.lengthSquared() > 1) {
                        item.setVelocity(way.normalize().multiply(0.5));
                    }
                }
            }
        }
    }

    // A placed magnet would become a normal lodestone
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (isMagnet(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }
}
