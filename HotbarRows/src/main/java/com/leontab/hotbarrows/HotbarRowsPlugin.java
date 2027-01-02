package com.leontab.hotbarrows;

import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

public class HotbarRowsPlugin extends JavaPlugin implements Listener {

    private Toggle toggle;

    @Override
    public void onEnable() {
        toggle = new Toggle(this, true);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "Changing rows");
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking() || !toggle.isOn(player)) {
            return;
        }
        event.setCancelled(true);
        PlayerInventory inventory = player.getInventory();
        ItemStack[] before = new ItemStack[36];
        for (int slot = 0; slot < 36; slot++) {
            before[slot] = inventory.getItem(slot);
        }
        // The lowest row is the one from slot 27 to 35
        for (int slot = 0; slot < 36; slot++) {
            inventory.setItem(slot, before[(slot + 27) % 36]);
        }
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 0.5f, 1.5f);
    }
}
