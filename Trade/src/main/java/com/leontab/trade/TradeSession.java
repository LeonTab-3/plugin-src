package com.leontab.trade;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * The window that both players look at. The items of the first player lie on the left, those of the second
 * player on the right, five rows of four slots each. The last row has the two buttons.
 */
class TradeSession implements InventoryHolder {

    private static final int ITEM_ROWS = 5;
    private static final int FIRST_BUTTON = 45;
    private static final int SECOND_BUTTON = 53;

    private final Player first;
    private final Player second;
    private final Inventory inventory;
    private boolean firstReady;
    private boolean secondReady;
    private long lastChange;
    private boolean ended;

    TradeSession(Player first, Player second) {
        this.first = first;
        this.second = second;
        inventory = Bukkit.createInventory(this, 54, first.getName() + " | " + second.getName());
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (!isItemSlot(slot)) {
                inventory.setItem(slot, border);
            }
        }
        updateButtons();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    Player getFirst() {
        return first;
    }

    Player getSecond() {
        return second;
    }

    private static boolean isItemSlot(int slot) {
        return slot < ITEM_ROWS * 9 && slot % 9 != 4;
    }

    boolean isOwnSlot(Player player, int slot) {
        return isItemSlot(slot) && (slot % 9 < 4) == player.equals(first);
    }

    boolean isOwnButton(Player player, int slot) {
        return slot == (player.equals(first) ? FIRST_BUTTON : SECOND_BUTTON);
    }

    /** Whoever changes their items, both have to agree again. */
    void itemsChanged(long now) {
        firstReady = false;
        secondReady = false;
        lastChange = now;
        updateButtons();
    }

    long millisSinceChange(long now) {
        return now - lastChange;
    }

    void toggleReady(Player player) {
        if (player.equals(first)) {
            firstReady = !firstReady;
        } else {
            secondReady = !secondReady;
        }
        updateButtons();
    }

    boolean isAgreed() {
        return firstReady && secondReady;
    }

    private void updateButtons() {
        inventory.setItem(FIRST_BUTTON, createButton(first, firstReady));
        inventory.setItem(SECOND_BUTTON, createButton(second, secondReady));
    }

    private static ItemStack createButton(Player player, boolean ready) {
        return createItem(ready ? Material.LIME_WOOL : Material.RED_WOOL,
                (ready ? ChatColor.GREEN + player.getName() + " agrees" : ChatColor.RED + player.getName()
                        + " does not agree yet"));
    }

    private static ItemStack createItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    /** Ends the trade. Only the first call does something, so the items can never be given out twice. */
    boolean end(boolean swap) {
        if (ended) {
            return false;
        }
        ended = true;
        List<ItemStack> ofFirst = takeItems(first);
        List<ItemStack> ofSecond = takeItems(second);
        give(swap ? second : first, ofFirst);
        give(swap ? first : second, ofSecond);
        return true;
    }

    private List<ItemStack> takeItems(Player owner) {
        List<ItemStack> items = new ArrayList<>();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (isOwnSlot(owner, slot) && item != null && !item.getType().isAir()) {
                items.add(item.clone());
                inventory.setItem(slot, null);
            }
        }
        return items;
    }

    private static void give(Player player, List<ItemStack> items) {
        for (ItemStack item : items) {
            if (player.isDead()) {
                // The inventory of a dead player is about to be emptied
                player.getWorld().dropItemNaturally(player.getLocation(), item);
                continue;
            }
            for (ItemStack rest : player.getInventory().addItem(item).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }
}
