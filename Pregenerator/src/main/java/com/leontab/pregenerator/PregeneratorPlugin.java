package com.leontab.pregenerator;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class PregeneratorPlugin extends JavaPlugin {

    private static final int MAX_DISTANCE = 10_000;

    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    /** Goes around the middle in a growing square. Returns x and z of a step. */
    static int[] spiral(int step) {
        if (step == 0) {
            return new int[]{0, 0};
        }
        int ring = (int) Math.ceil((Math.sqrt(step + 1) - 1) / 2);
        int side = ring * 2;
        int position = step - (side - 1) * (side - 1);
        int offset = position % side;
        return switch (position / side) {
            case 0 -> new int[]{ring, -ring + 1 + offset};
            case 1 -> new int[]{ring - 1 - offset, ring};
            case 2 -> new int[]{-ring, ring - 1 - offset};
            default -> new int[]{-ring + 1 + offset, -ring};
        };
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("stop")) {
            sender.sendMessage(ChatColor.YELLOW + (task == null ? "Nothing is running." : "Stopped."));
            stop();
            return true;
        }
        if (!args[0].matches("[1-9][0-9]{0,4}") || Integer.parseInt(args[0]) > MAX_DISTANCE) {
            sender.sendMessage(ChatColor.RED + "Use a number of blocks up to " + MAX_DISTANCE + ".");
            return true;
        }
        if (task != null) {
            sender.sendMessage(ChatColor.RED + "It is already running. Stop it with /pregen stop.");
            return true;
        }
        World world = sender instanceof Player player ? player.getWorld() : Bukkit.getWorlds().get(0);
        int width = Integer.parseInt(args[0]) / 16 * 2 + 1;
        sender.sendMessage(ChatColor.GREEN + "Creating " + width * width + " chunks around the spawn.");
        run(world, width * width);
        return true;
    }

    private void run(World world, int total) {
        int perTick = Math.max(1, Math.min(20, getConfig().getInt("chunks-per-tick", 1)));
        int middleX = world.getSpawnLocation().getBlockX() >> 4;
        int middleZ = world.getSpawnLocation().getBlockZ() >> 4;
        int[] step = {0};
        task = getServer().getScheduler().runTaskTimer(this, () -> {
            for (int i = 0; i < perTick && step[0] < total; i++) {
                int[] place = spiral(step[0]++);
                int x = middleX + place[0];
                int z = middleZ + place[1];
                boolean wasLoaded = world.isChunkLoaded(x, z);
                world.loadChunk(x, z, true);
                if (!wasLoaded) {
                    world.unloadChunkRequest(x, z);
                }
                if (step[0] % 1000 == 0) {
                    getLogger().info(step[0] + " of " + total + " chunks are ready.");
                }
            }
            if (step[0] >= total) {
                getLogger().info("All " + total + " chunks are ready.");
                stop();
            }
        }, 1, 1);
    }

    private void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
