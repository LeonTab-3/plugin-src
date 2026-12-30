package com.leontab.armorsets;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class ArmorSetsPlugin extends JavaPlugin {

    private static final Map<String, PotionEffectType> BONUS = Map.of("LEATHER", PotionEffectType.SPEED, "CHAINMAIL",
            PotionEffectType.JUMP, "GOLDEN", PotionEffectType.FAST_DIGGING, "IRON", PotionEffectType.DAMAGE_RESISTANCE,
            "DIAMOND", PotionEffectType.WATER_BREATHING, "NETHERITE", PotionEffectType.FIRE_RESISTANCE);

    private final Map<UUID, String> worn = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::check), 20,
                20);
    }

    /** Returns the kind of a full set, or an empty text. */
    static String set(ItemStack[] armor) {
        String kind = null;
        for (ItemStack part : armor) {
            String name = part == null ? "" : part.getType().name();
            String now = name.contains("_") ? name.substring(0, name.indexOf('_')) : "";
            if (!BONUS.containsKey(now) || kind != null && !kind.equals(now)) {
                return "";
            }
            kind = now;
        }
        return kind == null ? "" : kind;
    }

    private void check(Player player) {
        String kind = set(player.getInventory().getArmorContents());
        String before = kind.isEmpty() ? worn.remove(player.getUniqueId()) : worn.put(player.getUniqueId(), kind);
        if (kind.isEmpty()) {
            return;
        }
        if (!kind.equals(before)) {
            player.sendMessage(ChatColor.AQUA + "Full set: " + kind.charAt(0)
                    + kind.substring(1).toLowerCase(Locale.ROOT));
        }
        // It has to be renewed every second, so it ends soon after a part is gone
        player.addPotionEffect(new PotionEffect(BONUS.get(kind), 45, 0, true, false));
    }
}
