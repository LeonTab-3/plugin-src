package com.leontab.hotsprings;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class HotSpringsPlugin extends JavaPlugin {

    private static final Set<Material> HEAT = Set.of(Material.MAGMA_BLOCK, Material.CAMPFIRE, Material.SOUL_CAMPFIRE,
            Material.LAVA);
    private static final List<PotionEffectType> BAD = List.of(PotionEffectType.POISON, PotionEffectType.WEAKNESS,
            PotionEffectType.SLOW, PotionEffectType.SLOW_DIGGING, PotionEffectType.HUNGER);

    private final Map<UUID, Integer> bathing = new HashMap<>(); // Seconds

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, () -> {
            bathing.keySet().removeIf(id -> getServer().getPlayer(id) == null);
            getServer().getOnlinePlayers().forEach(this::check);
        }, 20, 20);
    }

    static boolean isWarm(Block feet) {
        // Magma turns the water above it into bubbles
        if (feet.getType() != Material.WATER && feet.getType() != Material.BUBBLE_COLUMN) {
            return false;
        }
        Block block = feet;
        for (int down = 0; down < 3; down++) {
            block = block.getRelative(BlockFace.DOWN);
            if (HEAT.contains(block.getType())) {
                return true;
            }
        }
        return false;
    }

    private void check(Player player) {
        if (!isWarm(player.getLocation().getBlock())) {
            bathing.remove(player.getUniqueId());
            return;
        }
        int seconds = bathing.merge(player.getUniqueId(), 1, Integer::sum);
        int needed = Math.max(1, getConfig().getInt("seconds", 5));
        if (seconds == needed) {
            player.sendMessage(ChatColor.AQUA + "Ahh, the warm water feels good.");
            BAD.forEach(player::removePotionEffect);
        }
        if (seconds >= needed) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0, true));
        }
    }
}
