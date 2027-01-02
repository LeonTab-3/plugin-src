package com.leontab.mirrorbuild;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.structure.Mirror;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class MirrorBuildPlugin extends JavaPlugin implements Listener {

    private static final int FAR = 64;

    private record Middle(Block block, boolean alongX, boolean alongZ) {
    }

    private final Map<UUID, Middle> mirrors = new HashMap<>();
    private boolean working; // The copies fire the same event again

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can build.");
            return true;
        }
        String way = args.length == 1 ? args[0].toLowerCase(Locale.ROOT) : "";
        if (!way.matches("x|z|both|off")) {
            return false;
        }
        if (!player.hasPermission("mirrorbuild.use")) {
            player.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (way.equals("off")) {
            mirrors.remove(player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + "The mirror is gone.");
        } else {
            mirrors.put(player.getUniqueId(), new Middle(player.getLocation().getBlock(), !way.equals("z"),
                    !way.equals("x")));
            player.sendMessage(ChatColor.GREEN + "The mirror stands here. Everything you place appears twice"
                    + (way.equals("both") ? " in both directions." : "."));
        }
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Middle middle = mirrors.get(event.getPlayer().getUniqueId());
        Block block = event.getBlock();
        if (working || middle == null || event instanceof BlockMultiPlaceEvent
                || !block.getWorld().equals(middle.block.getWorld()) || block.getState() instanceof TileState
                || event.getItemInHand().getType() != block.getType() || block.getBlockData() instanceof Door) {
            return;
        }
        int x = 2 * middle.block.getX() - block.getX();
        int z = 2 * middle.block.getZ() - block.getZ();
        if (Math.abs(x - block.getX()) > 2 * FAR || Math.abs(z - block.getZ()) > 2 * FAR) {
            return;
        }
        // The hand only pays for the first block after the event
        getServer().getScheduler().runTask(this, () -> {
            if (middle.alongX) {
                copy(event.getPlayer(), block, x, block.getZ(), true, false);
            }
            if (middle.alongZ) {
                copy(event.getPlayer(), block, block.getX(), z, false, true);
            }
            if (middle.alongX && middle.alongZ) {
                copy(event.getPlayer(), block, x, z, true, true);
            }
        });
    }

    private void copy(Player player, Block from, int x, int z, boolean flipX, boolean flipZ) {
        Block target = from.getWorld().getBlockAt(x, from.getY(), z);
        ItemStack cost = new ItemStack(from.getType().isItem() ? from.getType() : Material.AIR);
        boolean isCreative = player.getGameMode() == GameMode.CREATIVE;
        if (!target.getType().isAir() || cost.getType().isAir() || from.getType().isAir()
                || !isCreative && !player.getInventory().containsAtLeast(cost, 1)) {
            return;
        }
        BlockData data = from.getBlockData();
        // Only these look different in a mirror
        if (data instanceof Directional || data instanceof MultipleFacing) {
            data.mirror(flipX ? Mirror.FRONT_BACK : Mirror.LEFT_RIGHT);
            if (flipX && flipZ) {
                data.mirror(Mirror.LEFT_RIGHT);
            }
        }
        BlockState before = target.getState();
        target.setBlockData(data);
        BlockPlaceEvent check = new BlockPlaceEvent(target, before, target.getRelative(BlockFace.DOWN), cost, player,
                true, EquipmentSlot.HAND);
        working = true;
        try {
            getServer().getPluginManager().callEvent(check);
        } finally {
            working = false;
        }
        if (check.isCancelled() || !check.canBuild()) {
            before.update(true, false);
        } else if (!isCreative) {
            player.getInventory().removeItem(cost);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        mirrors.remove(event.getPlayer().getUniqueId());
    }
}
