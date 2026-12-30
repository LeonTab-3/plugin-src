package com.leontab.enderbag;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class EnderBagPlugin extends JavaPlugin implements Listener {

    private SpecialItem bag;

    @Override
    public void onEnable() {
        bag = new SpecialItem(this, "enderbag", Material.RABBIT_HIDE, "Ender bag",
                "Right-click to open your ender chest")
                .craftedFrom(1, "LLL", "LEL", "LLL", Map.of('L', Material.LEATHER, 'E', Material.ENDER_CHEST));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bag.give(sender, args);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction().name().startsWith("RIGHT_CLICK") && bag.is(event.getItem())) {
            event.setCancelled(true);
            player.openInventory(player.getEnderChest());
            player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 1, 1);
        }
    }
}
