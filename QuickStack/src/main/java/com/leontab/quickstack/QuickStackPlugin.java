package com.leontab.quickstack;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.stream.IntStream;
import java.util.stream.Stream;

public class QuickStackPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have items.");
            return true;
        }
        int moved = 0;
        int chests = 0;
        int radius = Math.max(1, Math.min(12, getConfig().getInt("radius", 6)));
        Block middle = player.getLocation().getBlock();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = middle.getRelative(x, y, z);
                    Material type = block.getType();
                    if ((type == Material.CHEST || type == Material.BARREL || type == Material.TRAPPED_CHEST)
                            && block.getState() instanceof Container chest && fits(player.getInventory(),
                            chest.getInventory()) && mayOpen(player, block)) {
                        moved += stack(player.getInventory(), chest.getInventory());
                        chests++;
                    }
                }
            }
        }
        player.sendMessage(moved == 0 ? ChatColor.YELLOW + "Nothing fits into the chests around you."
                : ChatColor.GREEN + "Moved " + moved + " items into " + chests + (chests == 1 ? " chest."
                : " chests."));
        return true;
    }

    /** Asks the plugins that lock chests or protect land. */
    private boolean mayOpen(Player player, Block block) {
        PlayerInteractEvent click = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.UP, EquipmentSlot.HAND);
        getServer().getPluginManager().callEvent(click);
        return click.useInteractedBlock() != Event.Result.DENY;
    }

    private static boolean has(Inventory chest, ItemStack item) {
        return Stream.of(chest.getContents()).anyMatch(other -> other != null && other.isSimilar(item));
    }

    private static boolean fits(Inventory from, Inventory chest) {
        return IntStream.range(9, 36).mapToObj(from::getItem).anyMatch(item -> item != null && !item.getType().isAir()
                && has(chest, item));
    }

    /** Returns how many items were moved. The hotbar stays. */
    static int stack(Inventory from, Inventory chest) {
        int moved = 0;
        for (int slot = 9; slot < 36; slot++) {
            ItemStack item = from.getItem(slot);
            if (item == null || item.getType().isAir() || !has(chest, item)) {
                continue;
            }
            int left = chest.addItem(item.clone()).values().stream().mapToInt(ItemStack::getAmount).sum();
            moved += item.getAmount() - left;
            if (left == 0) {
                from.setItem(slot, null);
            } else {
                item.setAmount(left);
                from.setItem(slot, item);
            }
        }
        return moved;
    }
}
