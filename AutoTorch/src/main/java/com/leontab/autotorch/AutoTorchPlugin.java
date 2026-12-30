package com.leontab.autotorch;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class AutoTorchPlugin extends JavaPlugin {

    private Toggle toggle;
    private int minLight;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minLight = Math.max(0, Math.min(13, getConfig().getInt("light", 3)));
        toggle = new Toggle(this, false);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check), 10, 10);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "The automatic torch");
    }

    private void check(Player player) {
        Block block = player.getLocation().getBlock();
        Block ground = block.getRelative(BlockFace.DOWN);
        if (!toggle.isOn(player) || player.isDead() || player.isSneaking()
                || player.getGameMode() != GameMode.SURVIVAL || !block.getType().isAir()
                || !ground.getType().isOccluding() || block.getLightFromBlocks() > minLight
                // Outside during the day torches would only be in the way
                || block.getLightFromSky() > 7 && player.getWorld().getTime() < 12_500) {
            return;
        }
        ItemStack torch = new ItemStack(Material.TORCH);
        if (!player.getInventory().containsAtLeast(torch, 1)) {
            return;
        }
        BlockState before = block.getState();
        block.setType(Material.TORCH);
        BlockPlaceEvent event = new BlockPlaceEvent(block, before, ground, torch, player, true, EquipmentSlot.HAND);
        getServer().getPluginManager().callEvent(event);
        if (event.isCancelled() || !event.canBuild()) {
            before.update(true, false);
        } else {
            player.getInventory().removeItem(torch);
        }
    }
}
