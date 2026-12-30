package com.leontab.endlessbucket;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Axolotl;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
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
