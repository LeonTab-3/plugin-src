package com.leontab.campfirerest;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CampfireRestPlugin extends JavaPlugin {

    private final Map<UUID, Location> places = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        long ticks = Math.max(1, Math.min(600, getConfig().getLong("seconds", 4))) * 20;
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::rest), ticks,
                ticks);
    }

    static boolean isFireNear(Block middle, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = middle.getRelative(x, y, z);
                    if ((block.getType() == Material.CAMPFIRE || block.getType() == Material.SOUL_CAMPFIRE)
                            && (!(block.getBlockData() instanceof Lightable fire) || fire.isLit())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void rest(Player player) {
        Location now = player.getLocation();
        Location before = places.put(player.getUniqueId(), now);
        // Only who stays at the same place rests
        boolean isStill = before != null && before.getWorld() == now.getWorld() && before.distanceSquared(now) < 0.25;
        double max = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        if (isStill && !player.isDead() && player.getHealth() < max
                && isFireNear(now.getBlock(), Math.max(1, Math.min(8, getConfig().getInt("radius", 4))))) {
            player.setHealth(Math.min(max, player.getHealth() + 1));
            player.playSound(now, Sound.BLOCK_CAMPFIRE_CRACKLE, 1, 1);
        }
    }
}
