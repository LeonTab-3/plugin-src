package com.leontab.darkfear;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class DarkFearPlugin extends JavaPlugin {

    private static final Sound[] SOUNDS = {Sound.AMBIENT_CAVE, Sound.ENTITY_ENDERMAN_STARE,
            Sound.ENTITY_WARDEN_HEARTBEAT};

    private final Map<UUID, Integer> afraid = new HashMap<>(); // Seconds in the dark

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, () -> {
            afraid.keySet().removeIf(id -> getServer().getPlayer(id) == null);
            getServer().getOnlinePlayers().forEach(player -> check(player,
                    player.getEyeLocation().getBlock().getLightLevel()));
        }, 20, 20);
    }

    private static boolean hasLight(Player player) {
        for (ItemStack item : List.of(player.getInventory().getItemInMainHand(),
                player.getInventory().getItemInOffHand())) {
            String name = item.getType().name();
            if (name.endsWith("TORCH") && !name.contains("REDSTONE") || name.endsWith("LANTERN")
                    || name.equals("GLOWSTONE") || name.equals("LAVA_BUCKET")) {
                return true;
            }
        }
        return false;
    }

    void check(Player player, int light) {
        if (light > 0 || hasLight(player) || player.hasPotionEffect(PotionEffectType.NIGHT_VISION)
                || player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            afraid.remove(player.getUniqueId());
            return;
        }
        int seconds = afraid.merge(player.getUniqueId(), 1, Integer::sum);
        int limit = Math.max(5, getConfig().getInt("seconds", 15));
        if (seconds == limit / 2) {
            player.sendMessage(ChatColor.DARK_GRAY + "Something is here. Make light!");
        }
        if (seconds % 5 != 0) {
            return;
        }
        player.playSound(player.getLocation(), SOUNDS[ThreadLocalRandom.current().nextInt(SOUNDS.length)], 0.7f, 0.8f);
        double damage = Math.max(0, getConfig().getDouble("damage", 1));
        if (seconds >= limit && player.getHealth() > damage + 1) {
            player.damage(damage);
        }
    }
}
