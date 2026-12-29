package com.leontab.soulbound;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class SoulboundPlugin extends JavaPlugin implements Listener {

    private NamespacedKey stoneKey;
    private NamespacedKey boundKey;

    @Override
    public void onEnable() {
        stoneKey = new NamespacedKey(this, "soul_stone");
        boundKey = new NamespacedKey(this, "bound");
        ShapedRecipe recipe = new ShapedRecipe(stoneKey, createStone());
        recipe.shape("LLL", "LEL", "LLL");
        recipe.setIngredient('L', Material.LAPIS_LAZULI);
        recipe.setIngredient('E', Material.ENDER_PEARL);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(stoneKey);
    }

    ItemStack createStone() {
        ItemStack stone = new ItemStack(Material.ENDER_EYE);
        ItemMeta meta = stone.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "Soul Stone");
        meta.setLore(List.of(ChatColor.GRAY + "Hold a tool or armor and use /bind"));
        meta.getPersistentDataContainer().set(stoneKey, PersistentDataType.BYTE, (byte) 1);
        stone.setItemMeta(meta);
        return stone;
    }

    private static boolean hasMark(ItemStack item, NamespacedKey key) {
        return item != null && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    boolean isBound(ItemStack item) {
        return hasMark(item, boundKey);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can bind items.");
            return true;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        // Only things that do not stack, so that nobody binds a whole stack of diamonds
        if (item.getType().isAir() || item.getMaxStackSize() > 1 || item.getType().getMaxDurability() == 0) {
            player.sendMessage(ChatColor.RED + "Hold a tool, a weapon or a piece of armor.");
        } else if (isBound(item)) {
            player.sendMessage(ChatColor.RED + "This item is already bound.");
        } else if (!takeStone(player.getInventory())) {
            player.sendMessage(ChatColor.RED + "You need a soul stone: an ender pearl with lapis lazuli around it.");
        } else {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>(meta.hasLore() ? meta.getLore() : List.of());
            lore.add(ChatColor.AQUA + "Soulbound");
            meta.setLore(lore);
            meta.getPersistentDataContainer().set(boundKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
            player.getInventory().setItemInMainHand(item);
            player.sendMessage(ChatColor.AQUA + "You keep this item when you die.");
        }
        return true;
    }

    private boolean takeStone(PlayerInventory inventory) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (hasMark(item, stoneKey)) {
                item.setAmount(item.getAmount() - 1);
                inventory.setItem(slot, item.getAmount() == 0 ? null : item);
                return true;
            }
        }
        return false;
    }

    // A soul stone still is an ender eye, so it could be thrown away by accident
    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (hasMark(event.getItem(), stoneKey)) {
            event.setCancelled(true);
        }
    }

    // First, so that no other plugin puts the bound items into a chest
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isBound);
    }

    // Last, because "keep inventory" would tell other plugins that nothing drops.
    // The server still drops everything in the list of drops, so the rest only has to leave the inventory.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void afterDeath(PlayerDeathEvent event) {
        PlayerInventory inventory = event.getEntity().getInventory();
        if (event.getKeepInventory()) {
            return;
        }
        boolean found = false;
        for (ItemStack item : inventory.getContents()) {
            found |= isBound(item);
        }
        if (!found) {
            return;
        }
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (!isBound(inventory.getItem(slot))) {
                inventory.setItem(slot, null);
            }
        }
        event.setKeepInventory(true);
    }
}
