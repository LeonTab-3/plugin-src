package com.leontab.skyisland;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class SkyIslandPlugin extends JavaPlugin {

    private DataFile data; // "count" and "islands.<uuid>": number

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "islands.yml");
    }

    /** Islands stand in rows of 100. */
    Location placeOf(World world, int number) {
        int distance = Math.max(64, getConfig().getInt("distance", 200));
        int start = getConfig().getInt("start", 20_000);
        int height = Math.max(world.getMinHeight() + 10, Math.min(world.getMaxHeight() - 20,
                getConfig().getInt("height", 200)));
        return new Location(world, start + number % 100 * distance, height, start + number / 100 * distance);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have an island.");
            return true;
        }
        World world = Bukkit.getWorld(getConfig().getString("world", "world"));
        if (world == null) {
            player.sendMessage(ChatColor.RED + "The world in the config.yml does not exist.");
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("visit")) {
            Player other = Bukkit.getPlayerExact(args[1]);
            String path = other == null ? null : "islands." + other.getUniqueId();
            if (path == null || !data.yaml.contains(path)) {
                player.sendMessage(ChatColor.RED + "This player is not online or has no island.");
            } else {
                teleport(player, placeOf(world, data.yaml.getInt(path)));
            }
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        String path = "islands." + player.getUniqueId();
        if (!data.yaml.contains(path)) {
            int number = data.yaml.getInt("count");
            data.yaml.set("count", number + 1);
            data.yaml.set(path, number);
            data.save();
            build(placeOf(world, number));
            player.sendMessage(ChatColor.GREEN + "Your island is ready!");
        }
        teleport(player, placeOf(world, data.yaml.getInt(path)));
        return true;
    }

    private static void teleport(Player player, Location middle) {
        Location target = middle.clone().add(0.5, 1, 0.5);
        // If somebody dug the middle away, nobody shall fall down
        if (!middle.getBlock().getType().isSolid()) {
            middle.getBlock().setType(Material.GRASS_BLOCK);
        }
        player.setFallDistance(0);
        player.teleport(target);
    }

    static void build(Location middle) {
        for (int y = 0; y > -4; y--) {
            int radius = 4 + y;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + z * z <= radius * radius + 1) {
                        middle.clone().add(x, y, z).getBlock().setType(y == 0 ? Material.GRASS_BLOCK
                                : y > -3 ? Material.DIRT : Material.STONE);
                    }
                }
            }
        }
        for (int y = 1; y <= 5; y++) {
            middle.clone().add(-2, y, 0).getBlock().setType(Material.OAK_LOG);
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 4; y <= 6; y++) {
                    Block block = middle.clone().add(-2 + x, y, z).getBlock();
                    if (block.getType().isAir()) {
                        // Leaves that players place never disappear
                        block.setType(Material.OAK_LEAVES);
                    }
                }
            }
        }
        Block chest = middle.clone().add(2, 1, 0).getBlock();
        chest.setType(Material.CHEST);
        if (chest.getState() instanceof Container container) {
            container.getInventory().addItem(new ItemStack(Material.LAVA_BUCKET), new ItemStack(Material.ICE, 2),
                    new ItemStack(Material.OAK_SAPLING, 2), new ItemStack(Material.BREAD, 8),
                    new ItemStack(Material.WHEAT_SEEDS, 4), new ItemStack(Material.BONE_MEAL, 8));
        }
    }
}
