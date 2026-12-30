package com.leontab.autotool;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class AutoToolPlugin extends JavaPlugin implements Listener {

    private Toggle toggle;

    @Override
    public void onEnable() {
        toggle = new Toggle(this, false);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "The automatic tool");
    }

    /** Returns the ending of the right tool, for example "_AXE", or null if every item is equally good. */
    static String toolFor(Material block) {
        if (block == Material.COBWEB || Tag.WOOL.isTagged(block)) {
            return block == Material.COBWEB ? "_SWORD" : "SHEARS";
        }
        if (Tag.LEAVES.isTagged(block)) {
            return "SHEARS";
        }
        if (Tag.MINEABLE_PICKAXE.isTagged(block)) {
            return "_PICKAXE";
        }
        if (Tag.MINEABLE_AXE.isTagged(block)) {
            return "_AXE";
        }
        if (Tag.MINEABLE_SHOVEL.isTagged(block)) {
            return "_SHOVEL";
        }
        return Tag.MINEABLE_HOE.isTagged(block) ? "_HOE" : null;
    }

    private static int qualityOf(ItemStack item, String tool) {
        if (item == null || !item.getType().name().endsWith(tool)) {
            return -1;
        }
        List<String> materials = List.of("WOODEN", "GOLDEN", "STONE", "IRON", "DIAMOND", "NETHERITE");
        return materials.indexOf(item.getType().name().split("_")[0]) * 10 + 10
                + item.getEnchantmentLevel(Enchantment.DIG_SPEED);
    }

    /** Returns the hotbar slot of the best tool, or -1. The tool in the hand wins when both are equal. */
    static int findBest(Player player, Material block) {
        String tool = toolFor(block);
        if (tool == null) {
            return -1;
        }
        int best = player.getInventory().getHeldItemSlot();
        int quality = qualityOf(player.getInventory().getItem(best), tool);
        for (int slot = 0; slot < 9; slot++) {
            int other = qualityOf(player.getInventory().getItem(slot), tool);
            if (other > quality) {
                best = slot;
                quality = other;
            }
        }
        return quality < 0 ? -1 : best;
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(BlockDamageEvent event) {
        Player player = event.getPlayer();
        // Sneaking keeps the item, for example to use Silk Touch on purpose
        if (!toggle.isOn(player) || player.isSneaking() || player.getGameMode() != GameMode.SURVIVAL) {
            return;
        }
        int best = findBest(player, event.getBlock().getType());
        if (best >= 0 && best != player.getInventory().getHeldItemSlot()) {
            player.getInventory().setHeldItemSlot(best);
        }
    }
}
