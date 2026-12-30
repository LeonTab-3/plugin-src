package com.leontab.sneakgrow;

import org.bukkit.Effect;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class SneakGrowPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Long> last = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Makes the plant one step older. Returns false if it is no plant or already ripe. */
    static boolean grow(Block block) {
        if (!Tag.CROPS.isTagged(block.getType()) || !(block.getBlockData() instanceof Ageable crop)
                || crop.getAge() >= crop.getMaximumAge()) {
            return false;
        }
        crop.setAge(crop.getAge() + 1);
        block.setBlockData(crop);
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent event) {
        long now = System.currentTimeMillis();
        // Programs that sneak all the time do not help
        if (!event.isSneaking() || now - last.getOrDefault(event.getPlayer().getUniqueId(), 0L) < 200) {
            return;
        }
        last.put(event.getPlayer().getUniqueId(), now);
        int radius = Math.max(0, Math.min(10, getConfig().getInt("radius", 3)));
        double chance = getConfig().getDouble("chance", 10);
        Block middle = event.getPlayer().getLocation().getBlock();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -1; y <= 1; y++) {
                    Block block = middle.getRelative(x, y, z);
                    if (ThreadLocalRandom.current().nextDouble(100) < chance && grow(block)) {
                        block.getWorld().playEffect(block.getLocation(), Effect.VILLAGER_PLANT_GROW, 3);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        last.remove(event.getPlayer().getUniqueId());
    }
}
