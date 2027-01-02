package com.leontab.snakesandladders;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/** A menu where nothing can be taken out. It tells the game which slots the player clicks. */
abstract class Menu implements InventoryHolder {

    private final Inventory inventory;

    Menu(int rows, String title) {
        inventory = Bukkit.createInventory(this, rows * 9, title);
    }

    static void register(JavaPlugin plugin) {
        plugin.getServer().getPluginManager().registerEvents(new Clicks(plugin), plugin);
    }

    /** Only slots of the menu itself get here. */
    abstract void click(Player player, int slot, boolean isRight);

    void close(Player player) {
    }

    void set(int slot, Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.WHITE + name);
        meta.setLore(List.of(lore));
        item.setItemMeta(meta);
        inventory.setItem(slot, item);
    }

    void open(Player player) {
        player.openInventory(inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    private static class Clicks implements Listener {

        private final JavaPlugin plugin;

        private Clicks(JavaPlugin plugin) {
            this.plugin = plugin;
        }

        @EventHandler
        public void onClick(InventoryClickEvent event) {
            if (event.getInventory().getHolder() instanceof Menu menu) {
                event.setCancelled(true);
                int slot = event.getRawSlot();
                // Two fast clicks are reported as two clicks and a double click. Without this they would be three.
                if (event.getClick() != ClickType.DOUBLE_CLICK && slot >= 0 && slot < menu.inventory.getSize()
                        && event.getWhoClicked() instanceof Player player) {
                    menu.click(player, slot, event.isRightClick());
                }
            }
        }

        @EventHandler
        public void onDrag(InventoryDragEvent event) {
            if (event.getInventory().getHolder() instanceof Menu) {
                event.setCancelled(true);
            }
        }

        @EventHandler
        public void onClose(InventoryCloseEvent event) {
            if (event.getInventory().getHolder() instanceof Menu menu && event.getPlayer() instanceof Player player) {
                menu.close(player);
            }
        }

        /** An open menu would stay without a game, and nobody would get back what is in it. */
        @EventHandler
        public void onDisable(PluginDisableEvent event) {
            if (!event.getPlugin().equals(plugin)) {
                return;
            }
            for (Player player : List.copyOf(Bukkit.getOnlinePlayers())) {
                Inventory open = player.getOpenInventory().getTopInventory();
                if (open != null && open.getHolder() instanceof Menu) {
                    player.closeInventory();
                }
            }
        }
    }
}
