package com.leontab.sprinkler;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class SprinklerPlugin extends JavaPlugin implements Listener {

    private SpecialItem sprinkler;
    private DataFile data; // "blocks": "world;x;y;z"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "sprinklers.yml");
        sprinkler = new SpecialItem(this, "sprinkler", Material.LIGHTNING_ROD, "Sprinkler", "Waters your field")
                .craftedFrom(1, " I ", "IWI", " I ", Map.of('I', Material.IRON_INGOT, 'W', Material.WATER_BUCKET));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> data.yaml.getStringList("blocks").forEach(this::water),
                200, 200);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return sprinkler.give(sender, args);
    }

    private static String textOf(Block block) {
        return block.getX() + ";" + block.getY() + ";" + block.getZ() + ";" + block.getWorld().getName();
    }

    private void water(String text) {
        String[] parts = text.split(";", 4);
        World world = Bukkit.getWorld(parts[3]);
        int x = Integer.parseInt(parts[0]);
        int z = Integer.parseInt(parts[2]);
        if (world == null || !world.isChunkLoaded(x >> 4, z >> 4)) {
            return;
        }
        Block middle = world.getBlockAt(x, Integer.parseInt(parts[1]), z);
        if (middle.getType() != Material.LIGHTNING_ROD) {
            change(text, false);
            return;
        }
        world.spawnParticle(Particle.WATER_SPLASH, middle.getLocation().add(0.5, 1.2, 0.5), 80, 2, 0.3, 2);
        int radius = Math.max(1, Math.min(10, getConfig().getInt("radius", 5)));
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius) {
                    for (int dy = -1; dy <= 1; dy++) {
                        update(middle.getRelative(dx, dy, dz));
                    }
                }
            }
        }
    }

    private void update(Block block) {
        if (block.getBlockData() instanceof Farmland ground && ground.getMoisture() < ground.getMaximumMoisture()) {
            ground.setMoisture(ground.getMaximumMoisture());
            block.setBlockData(ground);
        } else if (Tag.CROPS.isTagged(block.getType()) && block.getBlockData() instanceof Ageable crop
                && crop.getAge() < crop.getMaximumAge()
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("chance", 5)) {
            crop.setAge(crop.getAge() + 1);
            block.setBlockData(crop);
        }
    }

    private void change(String text, boolean add) {
        List<String> blocks = data.yaml.getStringList("blocks");
        blocks.remove(text);
        if (add) {
            blocks.add(text);
        }
        data.yaml.set("blocks", blocks);
        data.save();
    }

    boolean isSprinkler(Block block) {
        return block.getType() == Material.LIGHTNING_ROD && data.yaml.getStringList("blocks").contains(textOf(block));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (sprinkler.is(event.getItemInHand())) {
            change(textOf(event.getBlock()), true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (isSprinkler(event.getBlock())) {
            change(textOf(event.getBlock()), false);
            event.setDropItems(false);
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), sprinkler.create(1));
        }
    }
}
