package com.leontab.repairscroll;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class RepairScrollPlugin extends JavaPlugin implements Listener {

    private SpecialItem scroll;

    @Override
    public void onEnable() {
        scroll = new SpecialItem(this, "repairscroll", Material.PAPER, "Repair scroll",
                "Hold the broken item in your other hand").craftedFrom(1, " D ", " P ", " L ", Map.of('D',
                Material.DIAMOND, 'P', Material.PAPER, 'L', Material.LAPIS_LAZULI));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return scroll.give(sender, args);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || event.getHand() != EquipmentSlot.HAND
                || !scroll.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        ItemStack item = player.getInventory().getItemInOffHand();
        if (!(item.getItemMeta() instanceof Damageable meta) || meta.getDamage() == 0) {
            player.sendMessage(ChatColor.RED + "Hold a broken item in your other hand.");
            return;
        }
        meta.setDamage(0);
        item.setItemMeta(meta);
        player.getInventory().setItemInOffHand(item);
        event.getItem().setAmount(event.getItem().getAmount() - 1);
        player.sendMessage(ChatColor.GREEN + "It is as good as new.");
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1, 1);
    }
}
