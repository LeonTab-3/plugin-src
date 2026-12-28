package com.leontab.silkspawners;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class SilkSpawnersPlugin extends JavaPlugin implements Listener {

    private NamespacedKey mobKey;
    private double dropChance;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dropChance = getConfig().getDouble("drop-chance", 100);
        mobKey = new NamespacedKey(this, "mob");
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Runs late, so that plugins that protect land can forbid it first
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (block.getType() != Material.SPAWNER || player.getGameMode() == GameMode.CREATIVE
                || !tool.getType().name().endsWith("_PICKAXE") || !tool.containsEnchantment(Enchantment.SILK_TOUCH)
                || !player.hasPermission("silkspawners.mine")) {
            return;
        }
        // Otherwise placing and mining a spawner again and again would give endless experience
        event.setExpToDrop(0);
        if (ThreadLocalRandom.current().nextDouble(100) >= dropChance) {
            player.sendMessage(ChatColor.RED + "The spawner broke.");
            return;
        }
        EntityType mob = ((CreatureSpawner) block.getState()).getSpawnedType();
        block.getWorld().dropItemNaturally(block.getLocation(), createItem(mob));
    }

    /** Creates the item for a spawner. The mob is null for an empty spawner. */
    ItemStack createItem(EntityType mob) {
        ItemStack item = new ItemStack(Material.SPAWNER);
        if (mob != null) {
            ItemMeta meta = item.getItemMeta();
            String name = mob.name().toLowerCase(Locale.ROOT).replace('_', ' ');
            meta.setDisplayName(ChatColor.YELLOW + "Spawner: " + name);
            meta.getPersistentDataContainer().set(mobKey, PersistentDataType.STRING, mob.name());
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (event.getBlockPlaced().getType() != Material.SPAWNER || !item.hasItemMeta()) {
            return;
        }
        String mob = item.getItemMeta().getPersistentDataContainer().get(mobKey, PersistentDataType.STRING);
        if (mob == null) {
            return;
        }
        try {
            CreatureSpawner spawner = (CreatureSpawner) event.getBlockPlaced().getState();
            spawner.setSpawnedType(EntityType.valueOf(mob));
            spawner.update();
        } catch (IllegalArgumentException e) {
            getLogger().warning("This Minecraft version has no mob called " + mob + ".");
        }
    }
}
