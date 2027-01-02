package com.leontab.endlessbucket;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Axolotl;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class EndlessBucketPlugin extends JavaPlugin implements Listener {

    private SpecialItem bucket;

    @Override
    public void onEnable() {
        bucket = new SpecialItem(this, "endlessbucket", Material.WATER_BUCKET, "Endless bucket", "Never gets empty")
                .craftedFrom(1, " E ", "WDW", "   ", Map.of('E', Material.ENDER_PEARL, 'W', Material.WATER_BUCKET,
                        'D', Material.DIAMOND));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bucket.give(sender, args);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEmpty(PlayerBucketEmptyEvent event) {
        if (bucket.is(event.getPlayer().getInventory().getItem(event.getHand()))) {
            event.setItemStack(bucket.create(1));
        }
    }

    /** A cauldron would leave an empty normal bucket. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onCauldron(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.useInteractedBlock() == Event.Result.DENY
                || !block.getType().name().endsWith("CAULDRON") || !bucket.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Levelled water = (Levelled) Material.WATER_CAULDRON.createBlockData();
        water.setLevel(water.getMaximumLevel());
        block.setBlockData(water);
        block.getWorld().playSound(block.getLocation(), Sound.ITEM_BUCKET_EMPTY, 1, 1);
    }

    /** Catching a fish or feeding an axolotl would swallow the bucket. */
    @EventHandler(ignoreCancelled = true)
    public void onCatch(PlayerBucketEntityEvent event) {
        if (bucket.is(event.getOriginalBucket())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onAnimal(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Axolotl
                && bucket.is(event.getPlayer().getInventory().getItem(event.getHand()))) {
            event.setCancelled(true);
        }
    }
}
