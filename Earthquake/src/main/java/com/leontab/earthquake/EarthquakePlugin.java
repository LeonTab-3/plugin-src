package com.leontab.earthquake;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Only gravel, sand and similar blocks fall. Buildings stay whole. */
public class EarthquakePlugin extends JavaPlugin {

    private static final int STEP_TICKS = 4;

    private int steps;
    private double radius;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        steps = Math.max(1, Math.min(120, getConfig().getInt("seconds", 10))) * 20 / STEP_TICKS;
        radius = Math.max(3, Math.min(100, getConfig().getDouble("radius", 25)));
        getServer().getScheduler().runTaskTimer(this, () -> {
            List<Player> players = List.copyOf(Bukkit.getOnlinePlayers());
            if (!players.isEmpty() && ThreadLocalRandom.current().nextDouble(100)
                    < getConfig().getDouble("chance-per-hour", 10)) {
                start(players.get(ThreadLocalRandom.current().nextInt(players.size())).getLocation());
            }
        }, 72_000, 72_000);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 1) {
            return false;
        }
        Player player = args.length == 1 ? Bukkit.getPlayerExact(args[0]) : sender instanceof Player self ? self : null;
        if (player == null) {
            sender.sendMessage(ChatColor.RED + (args.length == 1 ? args[0] + " is not online." : "Name a player."));
        } else {
            start(player.getLocation());
            sender.sendMessage(ChatColor.YELLOW + "The ground shakes!");
        }
        return true;
    }

    private void start(Location middle) {
        int[] step = {0};
        getServer().getScheduler().runTaskTimer(this, task -> {
            shake(middle);
            if (++step[0] >= steps) {
                task.cancel();
            }
        }, 0, STEP_TICKS);
    }

    private void shake(Location middle) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        World world = middle.getWorld();
        for (Player player : world.getPlayers()) {
            double distance = player.getLocation().distance(middle);
            if (distance > radius) {
                continue;
            }
            player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.4f, 0.5f);
            if (!player.isFlying() && !player.isInsideVehicle() && player.isOnGround()) {
                // The closer, the stronger
                double power = 0.25 * (1 - distance / radius);
                player.setVelocity(player.getVelocity().add(new Vector(random.nextDouble(-power, power + 0.001), 0.1,
                        random.nextDouble(-power, power + 0.001))));
            }
        }
        for (int i = 0; i < 20; i++) {
            Block block = world.getBlockAt(middle.getBlockX() + random.nextInt((int) -radius, (int) radius),
                    middle.getBlockY() + random.nextInt(-5, 15),
                    middle.getBlockZ() + random.nextInt((int) -radius, (int) radius));
            if (canFall(block)) {
                BlockData data = block.getBlockData();
                block.setType(Material.AIR);
                world.spawnFallingBlock(block.getLocation().add(0.5, 0, 0.5), data);
            }
        }
    }

    static boolean canFall(Block block) {
        Material type = block.getType();
        return (type.hasGravity() && type != Material.DRAGON_EGG && !type.name().endsWith("ANVIL"))
                && block.getRelative(BlockFace.DOWN).getType().isAir();
    }
}
