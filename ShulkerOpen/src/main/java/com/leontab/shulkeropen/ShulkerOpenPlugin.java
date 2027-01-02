package com.leontab.shulkeropen;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class ShulkerOpenPlugin extends JavaPlugin implements Listener {

    /** The box that belongs to a menu. It must not move while it is open. */
    private static class Box implements InventoryHolder {

        private final int slot;
        private final ItemStack item;
        private Inventory inventory;

        private Box(int slot, ItemStack item) {
            this.slot = slot;
            this.item = item;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** In onDisable it would be too late, because a stopped plugin does not hear that a menu is closed. */
    @EventHandler
    public void onDisable(PluginDisableEvent event) {
        if (!event.getPlugin().equals(this)) {
            return;
        }
        for (Player player : List.copyOf(Bukkit.getOnlinePlayers())) {
            if (hasOpenBox(player)) {
                player.closeInventory();
            }
        }
    }

    static boolean hasOpenBox(Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        return top != null && top.getHolder() instanceof Box;
    }

    static boolean isBox(ItemStack item) {
        return item != null && item.getType().name().endsWith("SHULKER_BOX");
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (event.getAction() != Action.RIGHT_CLICK_AIR || event.getHand() != EquipmentSlot.HAND
                || !player.isSneaking() || !isBox(item) || item.getAmount() != 1) {
            return;
        }
        BlockStateMeta meta = (BlockStateMeta) item.getItemMeta();
        Box box = new Box(player.getInventory().getHeldItemSlot(), item.clone());
        box.inventory = Bukkit.createInventory(box, 27, meta.hasDisplayName() ? meta.getDisplayName() : "Shulker box");
        box.inventory.setContents(((Container) meta.getBlockState()).getInventory().getContents());
        player.openInventory(box.inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_SHULKER_BOX_OPEN, 1, 1);
    }

    /** Checks whether a click could move the open box or put a box into another one. */
    static boolean isForbidden(ItemStack current, ItemStack cursor, ItemStack hotbar) {
        return isBox(current) || isBox(cursor) || isBox(hotbar);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getHolder() instanceof Box) {
            ItemStack hotbar = event.getHotbarButton() >= 0
                    ? event.getWhoClicked().getInventory().getItem(event.getHotbarButton())
                    : event.getClick() == ClickType.SWAP_OFFHAND
                            ? event.getWhoClicked().getInventory().getItemInOffHand() : null;
            if (isForbidden(event.getCurrentItem(), event.getCursor(), hotbar)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrop(PlayerDropItemEvent event) {
        if (hasOpenBox(event.getPlayer())
                && isBox(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof Box box) || !(event.getPlayer() instanceof Player player)) {
            return;
        }
        ItemStack item = player.getInventory().getItem(box.slot);
        if (item == null || !item.equals(box.item)) {
            // Something took the box away. The items must not exist twice, so they stay in the box.
            getLogger().warning(player.getName() + " closed a shulker box that is not there anymore.");
            return;
        }
        BlockStateMeta meta = (BlockStateMeta) item.getItemMeta();
        Container container = (Container) meta.getBlockState();
        container.getInventory().setContents(event.getInventory().getContents());
        meta.setBlockState(container);
        item.setItemMeta(meta);
        player.getInventory().setItem(box.slot, item);
        player.playSound(player.getLocation(), Sound.BLOCK_SHULKER_BOX_CLOSE, 1, 1);
    }

    /** When a player dies, the inventory only closes after the items have fallen down. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player
                && hasOpenBox(player)) {
            player.closeInventory();
        }
    }
}
