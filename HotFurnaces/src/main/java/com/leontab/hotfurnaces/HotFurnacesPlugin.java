package com.leontab.hotfurnaces;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.FurnaceStartSmeltEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class HotFurnacesPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    double speedOf(Material below) {
        double speed = switch (below) {
            case LAVA -> getConfig().getDouble("lava-speed", 2.5);
            case MAGMA_BLOCK -> getConfig().getDouble("magma-speed", 1.5);
            default -> 1;
        };
        return Math.max(1, Math.min(20, speed));
    }

    static int faster(int ticks, double speed) {
        return Math.max(1, (int) Math.round(ticks / speed));
    }

    @EventHandler
    public void onStart(FurnaceStartSmeltEvent event) {
        double speed = speedOf(event.getBlock().getRelative(BlockFace.DOWN).getType());
        if (speed > 1) {
            event.setTotalCookTime(faster(event.getTotalCookTime(), speed));
        }
    }
}
