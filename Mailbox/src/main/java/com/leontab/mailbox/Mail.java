package com.leontab.mailbox;

import org.bukkit.inventory.ItemStack;

/** Either a letter or a parcel. The other one of text and item is null. */
record Mail(String sender, String text, ItemStack item) {
}
