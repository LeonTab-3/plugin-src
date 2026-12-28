package com.leontab.trashcan;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

public class TrashCanPlugin extends JavaPlugin implements Listener {

    private static class Can implements InventoryHolder {
        private final Inventory inventory = Bukkit.createInventory(this, 27, "Trash can");

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    // What everybody threw away last, in case it was a mistake
    private final Map<UUID, List<ItemStack>> last = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have something to throw away.");
            return true;
        }
        if (args.length == 0) {
            player.openInventory(new Can().getInventory());
            return true;
        }
        if (args.length != 1 || !args[0].equalsIgnoreCase("undo")) {
            return false;
        }
        List<ItemStack> items = last.remove(player.getUniqueId());
        if (items == null) {
            player.sendMessage(ChatColor.RED + "There is nothing to bring back.");
            return true;
        }
        for (ItemStack rest : player.getInventory().addItem(items.toArray(new ItemStack[0])).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
        player.sendMessage(ChatColor.GREEN + "You have your items back.");
        return true;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof Can can)) {
            return;
        }
        List<ItemStack> items = Stream.of(can.getInventory().getContents()).filter(Objects::nonNull).toList();
        if (!items.isEmpty()) {
            can.getInventory().clear();
            last.put(event.getPlayer().getUniqueId(), items);
            event.getPlayer().sendMessage(ChatColor.YELLOW + "The items are gone. A mistake? /trash undo");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        last.remove(event.getPlayer().getUniqueId());
    }
}
