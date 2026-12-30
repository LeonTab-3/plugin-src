package com.leontab.portableworkbench;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class PortableWorkbenchPlugin extends JavaPlugin implements Listener {

    private SpecialItem bench;

    @Override
    public void onEnable() {
        bench = new SpecialItem(this, "workbench", Material.CRAFTING_TABLE, "Portable workbench",
                "Right-click to craft").craftedFrom(1, "   ", "LCL", "   ", Map.of('L', Material.LEATHER, 'C',
                Material.CRAFTING_TABLE));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bench.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (bench.is(event.getItem())
                && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)) {
            // It must not be placed, or it becomes a normal one
            event.setCancelled(true);
            event.getPlayer().openWorkbench(null, true);
        }
    }
}
