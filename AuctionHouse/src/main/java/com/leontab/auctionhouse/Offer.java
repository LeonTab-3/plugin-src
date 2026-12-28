package com.leontab.auctionhouse;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

record Offer(int id, UUID seller, String sellerName, ItemStack item, int price) {
}
