package com.leontab.sellhand;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class SellHandPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    /** Pieces for one diamond, or 0 if nobody buys this. */
    private int price(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.isSimilar(new ItemStack(item.getType()))) {
            return 0;
        }
        return Math.max(0, getConfig().getInt("prices." + item.getType().name()));
    }

    /** Sells as much as possible of this item and returns the diamonds. */
    private int sell(Player player, ItemStack item) {
        int price = price(item);
        if (price == 0) {
            return 0;
        }
        ItemStack plain = new ItemStack(item.getType());
        int pieces = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            pieces += stack != null && stack.isSimilar(plain) ? stack.getAmount() : 0;
        }
        int diamonds = pieces / price;
        for (int left = diamonds * price; left > 0; left -= plain.getMaxStackSize()) {
            ItemStack part = plain.clone();
            part.setAmount(Math.min(left, plain.getMaxStackSize()));
            player.getInventory().removeItem(part);
        }
        return diamonds;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can sell something.");
            return true;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (command.getName().equals("worth")) {
            int price = price(hand);
            player.sendMessage(price == 0 ? ChatColor.RED + "Nobody buys this."
                    : ChatColor.YELLOW + "You get 1 diamond for " + price + " pieces.");
            return true;
        }
        if (args.length != 1 || !args[0].equalsIgnoreCase("hand") && !args[0].equalsIgnoreCase("all")) {
            return false;
        }
        int diamonds = 0;
        if (args[0].equalsIgnoreCase("hand")) {
            diamonds = sell(player, hand);
        } else {
            for (ItemStack item : player.getInventory().getStorageContents().clone()) {
                diamonds += sell(player, item);
            }
        }
        if (diamonds == 0) {
            player.sendMessage(ChatColor.RED + "There is nothing to sell, or you need more of it.");
        } else {
            Diamonds.give(player, diamonds);
            player.sendMessage(ChatColor.GREEN + "Sold! You got " + diamonds + " diamonds.");
        }
        return true;
    }
}
