package com.leontab.endlessparkour;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class EndlessParkourPlugin extends JavaPlugin implements Listener {

    private static final List<Material> COLORS = List.of(Material.RED_CONCRETE, Material.ORANGE_CONCRETE,
            Material.YELLOW_CONCRETE, Material.LIME_CONCRETE, Material.LIGHT_BLUE_CONCRETE, Material.PURPLE_CONCRETE);

    static class Run {

        Location before;
        final Deque<Block> blocks = new ArrayDeque<>();
        int jumps;
    }

    final Map<UUID, Run> runs = new HashMap<>();
    private Record record;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        record = new Record(this, false);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        getServer().getOnlinePlayers().forEach(player -> end(player, false));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can jump.");
        } else if (runs.containsKey(player.getUniqueId())) {
            end(player, true);
        } else {
            begin(player);
        }
        return true;
    }

    private void begin(Player player) {
        int height = Math.max(10, Math.min(200, getConfig().getInt("height", 60)));
        int y = Math.min(player.getWorld().getMaxHeight() - 40, player.getLocation().getBlockY() + height);
        Block first = player.getWorld().getBlockAt(player.getLocation().getBlockX(), y,
                player.getLocation().getBlockZ());
        if (player.isInsideVehicle() || player.isGliding()) {
            player.sendMessage(ChatColor.RED + "Stand on the ground first.");
            return;
        }
        for (int i = 0; i < 4; i++) {
            if (!first.getRelative(0, i, 0).getType().isAir()) {
                player.sendMessage(ChatColor.RED + "There is no room above you.");
                return;
            }
        }
        Run run = new Run();
        run.before = player.getLocation();
        runs.put(player.getUniqueId(), run);
        put(run, first);
        put(run, next(first, 0, new Random()));
        player.setFallDistance(0);
        player.teleport(first.getLocation().clone().add(0.5, 1, 0.5));
        player.sendMessage(ChatColor.AQUA + "Jump! Use the command again to stop.");
    }

    private static void put(Run run, Block block) {
        block.setType(COLORS.get(run.jumps % COLORS.size()));
        run.blocks.addLast(block);
    }

    /** Every jump is possible: at most three blocks of air, and only two of them if it goes up. */
    static Block next(Block last, int jumps, Random random) {
        int up = random.nextInt(3) - 1;
        int most = up > 0 ? 3 : 4;
        int far = Math.min(most, 2 + random.nextInt(jumps < 10 ? 2 : 3));
        int side = random.nextInt(3) - 1;
        // The way always goes to the south, so nobody jumps into the old blocks
        return last.getRelative(side, up, far == 4 && side != 0 ? 3 : far);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Run run = runs.get(event.getPlayer().getUniqueId());
        if (run != null && event.getTo() != null) {
            check(event.getPlayer(), run, event.getTo());
        }
    }

    /** Whoever goes home with a command should also arrive there. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Run run = runs.get(event.getPlayer().getUniqueId());
        Location to = event.getTo();
        if (run != null && to != null && (!run.before.getWorld().equals(to.getWorld())
                || to.distanceSquared(run.blocks.peekLast().getLocation()) > 400)) {
            runs.remove(event.getPlayer().getUniqueId());
            run.blocks.forEach(block -> block.setType(Material.AIR));
        }
    }

    void check(Player player, Run run, Location now) {
        Block target = run.blocks.peekLast();
        if (now.getY() < Math.min(target.getY(), run.blocks.peekFirst().getY()) - 4) {
            getServer().getScheduler().runTask(this, () -> end(player, true));
            return;
        }
        boolean isThere = Math.abs(now.getX() - target.getX() - 0.5) < 0.85
                && Math.abs(now.getZ() - target.getZ() - 0.5) < 0.85 && Math.abs(now.getY() - target.getY() - 1) < 0.1;
        if (!isThere) {
            return;
        }
        run.jumps++;
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1 + run.jumps % 12 / 12f);
        Block next = next(target, run.jumps, new Random());
        // The way must stay in the free air
        int low = run.before.getBlockY() + 8;
        if (next.getY() < low || next.getY() > next.getWorld().getMaxHeight() - 5) {
            next = next.getWorld().getBlockAt(next.getX(), target.getY(), next.getZ());
        }
        if (!next.getType().isAir()) {
            player.sendMessage(ChatColor.YELLOW + "Something is in the way, so the run ends here.");
            getServer().getScheduler().runTask(this, () -> end(player, true));
            return;
        }
        put(run, next);
        while (run.blocks.size() > 3) {
            run.blocks.removeFirst().setType(Material.AIR);
        }
    }

    private void end(Player player, boolean withResult) {
        Run run = runs.remove(player.getUniqueId());
        if (run == null) {
            return;
        }
        run.blocks.forEach(block -> block.setType(Material.AIR));
        player.setFallDistance(0);
        player.teleport(run.before);
        if (withResult) {
            player.sendMessage(ChatColor.GREEN + "You made " + run.jumps + (run.jumps == 1 ? " jump." : " jumps."));
            if (run.jumps > 0) {
                record.add(player, run.jumps);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        for (Run run : runs.values()) {
            if (run.blocks.contains(event.getBlock())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Run run = runs.remove(event.getEntity().getUniqueId());
        if (run != null) {
            run.blocks.forEach(block -> block.setType(Material.AIR));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        end(event.getPlayer(), false);
    }
}
