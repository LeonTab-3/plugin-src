package com.leontab.sickle;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class SicklePlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> SEEDS = Map.of(Material.WHEAT, Material.WHEAT_SEEDS,
            Material.CARROTS, Material.CARROT, Material.POTATOES, Material.POTATO, Material.BEETROOTS,
            Material.BEETROOT_SEEDS, Material.NETHER_WART, Material.NETHER_WART);

    private SpecialItem sickle;
    private boolean working; // The blocks around fire the same event again

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sickle = new SpecialItem(this, "sickle", Material.IRON_HOE, "Sickle", "Harvests a big square")
                .craftedFrom(1, "II ", "  I", " S ", Map.of('I', Material.IRON_INGOT, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return sickle.give(sender, args);
    }

    static boolean isRipe(Block block) {
        return SEEDS.containsKey(block.getType()) && block.getBlockData() instanceof Ageable crop
                && crop.getAge() == crop.getMaximumAge();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (working || !isRipe(event.getBlock()) || !sickle.is(player.getInventory().getItemInMainHand())) {
            return;
        }
        event.setCancelled(true);
        int radius = Math.max(0, Math.min(5, getConfig().getInt("radius", 2)));
        working = true;
        try {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = event.getBlock().getRelative(x, 0, z);
                    if (isRipe(block) && (x == 0 && z == 0 || mayBreak(player, block))) {
                        harvest(player, block);
                    }
                }
            }
        } finally {
            working = false;
        }
    }

    /** Asks the plugins that protect land. */
    private boolean mayBreak(Player player, Block block) {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private void harvest(Player player, Block block) {
        Material seed = SEEDS.get(block.getType());
        boolean planted = false;
        for (ItemStack drop : block.getDrops(player.getInventory().getItemInMainHand())) {
            if (!planted && drop.getType() == seed) {
                planted = true;
                drop.setAmount(drop.getAmount() - 1);
            }
            if (drop.getAmount() > 0) {
                block.getWorld().dropItemNaturally(block.getLocation(), drop);
            }
        }
        if (planted) {
            Ageable crop = (Ageable) block.getBlockData();
            crop.setAge(0);
            block.setBlockData(crop);
        } else {
            block.setType(Material.AIR);
        }
    }
}
