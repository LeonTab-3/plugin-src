package com.leontab.beeinfo;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Lightable;
import org.bukkit.block.data.type.Beehive;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public class BeeInfoPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    static String describe(int honey, int maximum, int bees, boolean smoke) {
        String bar = ChatColor.GOLD + "■".repeat(honey) + ChatColor.GRAY + "■".repeat(maximum - honey);
        return bar + ChatColor.YELLOW + "  " + bees + (bees == 1 ? " bee" : " bees") + " inside"
                + (honey == maximum ? smoke ? ChatColor.GREEN + "  You can harvest it safely."
                : ChatColor.RED + "  Full, but without a campfire the bees get angry!" : "");
    }

    /** A campfire up to five blocks below calms the bees down. */
    static boolean hasSmoke(Block hive) {
        for (int i = 1; i <= 5; i++) {
            Block below = hive.getRelative(BlockFace.DOWN, i);
            if (below.getType() == Material.CAMPFIRE || below.getType() == Material.SOUL_CAMPFIRE) {
                return !(below.getBlockData() instanceof Lightable fire) || fire.isLit();
            }
            if (below.getType().isSolid()) {
                return false;
            }
        }
        return false;
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getHand() == EquipmentSlot.HAND
                && event.getPlayer().isSneaking() && event.getItem() == null
                && event.getClickedBlock().getBlockData() instanceof Beehive hive
                && event.getClickedBlock().getState() instanceof org.bukkit.block.Beehive state) {
            event.getPlayer().sendMessage(describe(hive.getHoneyLevel(), hive.getMaximumHoneyLevel(),
                    state.getEntityCount(), hasSmoke(event.getClickedBlock())));
        }
    }
}
