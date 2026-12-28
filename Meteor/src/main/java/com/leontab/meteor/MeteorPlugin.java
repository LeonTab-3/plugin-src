package com.leontab.meteor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Only air is replaced, so a meteor never destroys what players built. */
public class MeteorPlugin extends JavaPlugin {

    private static final int RADIUS = 2;

    private final Random random = new Random();
    private final Map<Material, Integer> blocks = new LinkedHashMap<>();
    private int minDistance;
    private int maxDistance;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minDistance = Math.max(0, getConfig().getInt("min-distance", 40));
        maxDistance = Math.max(minDistance, Math.min(500, getConfig().getInt("max-distance", 100)));
        ConfigurationSection section = getConfig().getConfigurationSection("blocks");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Material material = Material.matchMaterial(name);
                if (material != null && material.isBlock() && section.getInt(name) > 0) {
                    blocks.put(material, section.getInt(name));
                } else {
                    getLogger().warning("The block " + name + " in the config.yml is wrong.");
                }
            }
        }
        if (blocks.isEmpty()) {
            blocks.put(Material.MAGMA_BLOCK, 1);
        }
        long ticks = Math.max(0, getConfig().getLong("minutes", 60)) * 60 * 20;
        if (ticks > 0) {
            getServer().getScheduler().runTaskTimer(this, () -> fall(), ticks, ticks);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (fall() == null) {
            sender.sendMessage(ChatColor.RED + "Somebody has to be in the Overworld.");
        }
        return true;
    }

    /** Returns the middle of the meteor, or null if nobody is in a normal world. */
    Location fall() {
        List<? extends Player> players = Bukkit.getOnlinePlayers().stream()
                .filter(player -> player.getWorld().getEnvironment() == World.Environment.NORMAL).toList();
        if (players.isEmpty()) {
            return null;
        }
        Location start = players.get(random.nextInt(players.size())).getLocation();
        double angle = random.nextDouble() * 2 * Math.PI;
        double distance = minDistance + random.nextDouble() * (maxDistance - minDistance);
        World world = start.getWorld();
        int x = (int) Math.floor(start.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(start.getZ() + Math.sin(angle) * distance);
        // Half of the lowest layer is in the ground
        int y = Math.min(world.getMaxHeight() - RADIUS - 1, world.getHighestBlockYAt(x, z) + RADIUS);
        Location middle = new Location(world, x, y, z);
        build(middle.getBlock());
        world.playSound(middle, Sound.ENTITY_GENERIC_EXPLODE, 10, 0.5f);
        Bukkit.broadcastMessage(ChatColor.GOLD + "A meteor landed at x " + x + ", y " + y + ", z " + z + "!");
        return middle;
    }

    private void build(Block middle) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    Block block = middle.getRelative(x, y, z);
                    if (x * x + y * y + z * z <= RADIUS * RADIUS + 1 && block.getType().isAir()) {
                        block.setType(pickBlock());
                    }
                }
            }
        }
    }

    private Material pickBlock() {
        int number = random.nextInt(blocks.values().stream().mapToInt(Integer::intValue).sum());
        for (Map.Entry<Material, Integer> entry : blocks.entrySet()) {
            number -= entry.getValue();
            if (number < 0) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("The chances do not add up");
    }
}
