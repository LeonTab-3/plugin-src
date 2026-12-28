package com.leontab.auctionhouse;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** One open window of the auction house. */
class AuctionMenu implements InventoryHolder {

    static final int PREVIOUS_SLOT = 45;
    static final int NEXT_SLOT = 53;
    private static final int PAGE_SIZE = 45;

    private final Inventory inventory = Bukkit.createInventory(this, 54, "Auction house");
    private final UUID viewer;
    private final String currencyName;
    private List<Offer> shown = List.of();
    private int page;

    AuctionMenu(UUID viewer, String currencyName) {
        this.viewer = viewer;
        this.currencyName = currencyName;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    void turnPage(int by) {
        page += by;
    }

    void show(List<Offer> offers) {
        int lastPage = Math.max(0, (offers.size() - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, lastPage));
        int start = page * PAGE_SIZE;
        shown = List.copyOf(offers.subList(start, Math.min(start + PAGE_SIZE, offers.size())));

        inventory.clear();
        for (int i = 0; i < shown.size(); i++) {
            inventory.setItem(i, createIcon(shown.get(i)));
        }
        if (page > 0) {
            inventory.setItem(PREVIOUS_SLOT, createArrow("Previous page"));
        }
        if (page < lastPage) {
            inventory.setItem(NEXT_SLOT, createArrow("Next page"));
        }
    }

    /** Returns the offer in this slot, or null. */
    Offer getOffer(int slot) {
        return slot >= 0 && slot < shown.size() ? shown.get(slot) : null;
    }

    private ItemStack createIcon(Offer offer) {
        ItemStack icon = offer.item().clone();
        ItemMeta meta = icon.getItemMeta();
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add(ChatColor.GOLD + "Price: " + offer.price() + "x " + currencyName);
        lore.add(ChatColor.GRAY + "Seller: " + offer.sellerName());
        lore.add(ChatColor.YELLOW + (offer.seller().equals(viewer) ? "Click to take it back" : "Click to buy"));
        meta.setLore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    private static ItemStack createArrow(String name) {
        ItemStack arrow = new ItemStack(Material.ARROW);
        ItemMeta meta = arrow.getItemMeta();
        meta.setDisplayName(ChatColor.WHITE + name);
        arrow.setItemMeta(meta);
        return arrow;
    }
}
