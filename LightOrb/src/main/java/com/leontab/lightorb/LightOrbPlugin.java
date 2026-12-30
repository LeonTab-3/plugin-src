package com.leontab.lightorb;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LightOrbPlugin extends JavaPlugin {

    private SpecialItem orb;
    final Set<Block> lights = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        orb = new SpecialItem(this, "lightorb", Material.SNOWBALL, "Light orb", "Throw it into the dark").craftedFrom(8,
                " G ", "GLG", " G ", Map.of('G', Material.GLASS, 'L', Material.GLOWSTONE));
        new Thrown(this, orb, (place, player) -> light(place));
    }

    @Override
    public void onDisable() {
        lights.forEach(LightOrbPlugin::turnOff);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return orb.give(sender, args);
    }

    private static void turnOff(Block block) {
        if (block.getType() == Material.LIGHT) {
            block.setType(Material.AIR);
        }
    }

    void light(Location place) {
        Block free = null;
        // The orb may be inside of the block that it has hit
        for (BlockFace face : List.of(BlockFace.SELF, BlockFace.UP, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST,
                BlockFace.WEST, BlockFace.DOWN)) {
            Material type = place.getBlock().getRelative(face).getType();
            if (free == null && (type == Material.AIR || type == Material.CAVE_AIR)) {
                free = place.getBlock().getRelative(face);
            }
        }
        if (free == null) {
            return;
        }
        Block light = free;
        light.setType(Material.LIGHT);
        lights.add(light);
        place.getWorld().playSound(place, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1);
        long time = Math.max(1, Math.min(600, getConfig().getInt("minutes", 5))) * 1200L;
        getServer().getScheduler().runTaskLater(this, () -> {
            if (lights.remove(light)) {
                turnOff(light);
            }
        }, time);
    }
}
