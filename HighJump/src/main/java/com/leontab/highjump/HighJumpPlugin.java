package com.leontab.highjump;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class HighJumpPlugin extends JavaPlugin {

    /** Two free blocks above something solid. */
    static boolean canStand(World world, int x, int y, int z) {
        return y > world.getMinHeight() && y < world.getMaxHeight() - 1
                && world.getBlockAt(x, y - 1, z).getType().isSolid()
                && isFree(world.getBlockAt(x, y, z)) && isFree(world.getBlockAt(x, y + 1, z));
    }

    private static boolean isFree(Block block) {
        return !block.getType().isSolid() && block.getType() != Material.LAVA;
    }

    /** Returns the height to stand on, or null. */
    static Integer find(Location from, String way) {
        World world = from.getWorld();
        int y = from.getBlockY();
        int step = way.equals("ascend") ? 1 : -1;
        // Nobody should get through the bedrock on top of the Nether
        int top = world.getEnvironment() == World.Environment.NETHER && y < 127 ? 126 : world.getMaxHeight() - 1;
        // From above for the highest place, otherwise away from the player
        for (int i = way.equals("top") ? top - 1 : y + step; i > world.getMinHeight() && i < top; i += step) {
            if (way.equals("top") && i <= y) {
                return null;
            }
            if (canStand(world, from.getBlockX(), i, from.getBlockZ())) {
                return i;
            }
        }
        return null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can move.");
            return true;
        }
        Integer height = find(player.getLocation(), command.getName());
        if (height == null) {
            player.sendMessage(ChatColor.RED + "There is no place to stand.");
        } else {
            Location target = player.getLocation();
            target.setY(height);
            player.teleport(target);
            player.sendMessage(ChatColor.GREEN + "You are at height " + height + ".");
        }
        return true;
    }
}
