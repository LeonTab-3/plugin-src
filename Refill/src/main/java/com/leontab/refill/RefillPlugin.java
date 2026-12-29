package com.leontab.refill;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Predicate;

public class RefillPlugin extends JavaPlugin implements Listener {

    private static final int FIRST_SLOT = 9; // Never takes items from the hotbar
    private static final int LAST_SLOT = 35;
    private static final int OFF_HAND_SLOT = 40;

    private NamespacedKey offKey; // On players who do not want this

    @Override
    public void onEnable() {
        offKey = new NamespacedKey(this, "off");
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean isOn(Player player) {
        return !player.getPersistentDataContainer().has(offKey, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        if (isOn(player)) {
            player.getPersistentDataContainer().set(offKey, PersistentDataType.BYTE, (byte) 1);
            player.sendMessage(ChatColor.YELLOW + "Your hand is not refilled anymore.");
        } else {
            player.getPersistentDataContainer().remove(offKey);
            player.sendMessage(ChatColor.GREEN + "Your hand is refilled now.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack used = event.getItemInHand().clone();
        refillSoon(event.getPlayer(), event.getHand(), used::isSimilar);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        ItemStack used = event.getItem().clone();
        refillSoon(event.getPlayer(), event.getHand(), used::isSimilar);
    }

    // A new tool never has the same damage and enchantments
    @EventHandler(priority = EventPriority.MONITOR)
    public void onToolBreak(PlayerItemBreakEvent event) {
        Material type = event.getBrokenItem().getType();
        PlayerInventory inventory = event.getPlayer().getInventory();
        if (inventory.getItemInMainHand().getType() == type) {
            refillSoon(event.getPlayer(), EquipmentSlot.HAND, item -> item.getType() == type);
        } else if (inventory.getItemInOffHand().getType() == type) {
            refillSoon(event.getPlayer(), EquipmentSlot.OFF_HAND, item -> item.getType() == type);
        }
    }

    private void refillSoon(Player player, EquipmentSlot hand, Predicate<ItemStack> fits) {
        if (!isOn(player)) {
            return;
        }
        int slot = hand == EquipmentSlot.OFF_HAND ? OFF_HAND_SLOT : player.getInventory().getHeldItemSlot();
        // The server takes the item away after the event
        getServer().getScheduler().runTask(this, () -> {
            if (player.isOnline() && !player.isDead()) {
                refill(player.getInventory(), slot, fits);
            }
        });
    }

    private static void refill(PlayerInventory inventory, int slot, Predicate<ItemStack> fits) {
        if (!isEmpty(inventory.getItem(slot))) {
            return;
        }
        for (int from = FIRST_SLOT; from <= LAST_SLOT; from++) {
            ItemStack item = inventory.getItem(from);
            if (!isEmpty(item) && fits.test(item)) {
                inventory.setItem(from, null);
                inventory.setItem(slot, item);
                return;
            }
        }
    }

    private static boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir();
    }
}
