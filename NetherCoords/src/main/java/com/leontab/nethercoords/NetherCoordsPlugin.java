package com.leontab.nethercoords;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class NetherCoordsPlugin extends JavaPlugin {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this.");
            return true;
        }
        if (args.length != 0 && (args.length != 2 || !args[0].matches("-?[0-9]{1,8}")
                || !args[1].matches("-?[0-9]{1,8}"))) {
            return false;
        }
        int x = args.length == 2 ? Integer.parseInt(args[0]) : player.getLocation().getBlockX();
        int z = args.length == 2 ? Integer.parseInt(args[1]) : player.getLocation().getBlockZ();
        World.Environment environment = player.getWorld().getEnvironment();
        player.sendMessage(switch (environment) {
            case NORMAL -> text(x, z, "the Nether", Math.floorDiv(x, 8), Math.floorDiv(z, 8));
            case NETHER -> text(x, z, "the overworld", x * 8L, z * 8L);
            default -> ChatColor.RED + "Portals do not work in this world.";
        });
        return true;
    }

    static String text(int x, int z, String world, long otherX, long otherZ) {
        return ChatColor.YELLOW + "" + x + ", " + z + ChatColor.GRAY + " is in " + world + " at " + ChatColor.GREEN
                + otherX + ", " + otherZ;
    }
}
