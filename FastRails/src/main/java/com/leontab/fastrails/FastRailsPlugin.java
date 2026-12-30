package com.leontab.fastrails;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Minecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.Map;

public class FastRailsPlugin extends JavaPlugin implements Listener {

    private static final double NORMAL = 0.4;

    private final Map<Material, Double> speeds = new EnumMap<>(Material.class);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigurationSection section = getConfig().getConfigurationSection("blocks");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Material material = Material.matchMaterial(name);
                if (material == null) {
                    getLogger().warning("The block \"" + name + "\" in the config.yml does not exist.");
                } else {
                    // Faster carts jump off the rails
                    speeds.put(material, Math.max(0.05, Math.min(1.5, section.getDouble(name))));
                }
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns the speed for the block below the rail, or 0 if the cart is not on a rail. */
    double speedAt(Block block) {
        return Tag.RAILS.isTagged(block.getType())
                ? speeds.getOrDefault(block.getRelative(BlockFace.DOWN).getType(), NORMAL) : 0;
    }

    @EventHandler
    public void onMove(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Minecart cart)
                || event.getFrom().getBlock().equals(event.getTo().getBlock())) {
            return;
        }
        double speed = speedAt(event.getTo().getBlock());
        if (speed > 0 && cart.getMaxSpeed() != speed) {
            cart.setMaxSpeed(speed);
        }
    }
}
