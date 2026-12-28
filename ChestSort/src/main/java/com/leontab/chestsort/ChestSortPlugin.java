package com.leontab.chestsort;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Clicking next to the window of an open chest sorts the chest. */
public class ChestSortPlugin extends JavaPlugin implements Listener {

    private static final int HOTBAR_SIZE = 9;
    private static final int STORAGE_END = 36;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have an inventory.");
            return true;
        }
        sort(player.getInventory(), HOTBAR_SIZE, STORAGE_END);
        player.sendMessage(ChatColor.GREEN + "Your inventory is sorted.");
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        ItemStack cursor = event.getCursor();
        // With an item on the cursor, this click throws the item away
        if (event.getSlotType() != InventoryType.SlotType.OUTSIDE || !event.isLeftClick()
                || cursor != null && !cursor.getType().isAir()) {
            return;
        }
        Inventory inventory = event.getView().getTopInventory();
        if (isStorage(inventory)) {
            event.setCancelled(true);
            sort(inventory, 0, inventory.getSize());
        }
    }

    private static boolean isStorage(Inventory inventory) {
        InventoryType type = inventory.getType();
        // The menus of other plugins look like chests, but have no location in the world
        return type == InventoryType.ENDER_CHEST
                || (type == InventoryType.CHEST || type == InventoryType.BARREL || type == InventoryType.SHULKER_BOX)
                && inventory.getLocation() != null;
    }

    /** Sorts the slots from the first one up to, but not including, the last one. */
    static void sort(Inventory inventory, int from, int to) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = from; slot < to; slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && !item.getType().isAir()) {
                addTo(stacks, item.clone());
            }
        }
        stacks.sort(Comparator.comparing((ItemStack item) -> item.getType().name())
                .thenComparing(Comparator.comparingInt(ItemStack::getAmount).reversed()));
        for (int slot = from; slot < to; slot++) {
            inventory.setItem(slot, slot - from < stacks.size() ? stacks.get(slot - from) : null);
        }
    }

    // Fills up the stacks that are already there. This never needs more slots than before.
    private static void addTo(List<ItemStack> stacks, ItemStack item) {
        int left = item.getAmount();
        for (ItemStack stack : stacks) {
            int room = stack.getMaxStackSize() - stack.getAmount();
            if (left > 0 && room > 0 && stack.isSimilar(item)) {
                int moved = Math.min(room, left);
                stack.setAmount(stack.getAmount() + moved);
                left -= moved;
            }
        }
        if (left > 0) {
            item.setAmount(left);
            stacks.add(item);
        }
    }
}
