package com.leontab.acidrain;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class AcidRainPlugin extends JavaPlugin {

    private double damage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        damage = Math.max(0, getConfig().getDouble("damage", 1));
        if (getConfig().getBoolean("enabled")) {
            long ticks = Math.max(1, getConfig().getLong("every-seconds", 3)) * 20;
            getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check), ticks,
                    ticks);
        }
    }

    boolean isWet(Player player) {
        Location head = player.getEyeLocation();
        World world = head.getWorld();
        if (!world.hasStorm() || !getConfig().getStringList("worlds").contains(world.getName())
                || world.getHighestBlockYAt(head) > head.getBlockY()) {
            return false;
        }
        // In the desert it never rains, and in the snow it does not hurt
        double temperature = head.getBlock().getTemperature();
        return temperature > 0.15 && temperature < 1;
    }

    private void check(Player player) {
        if (player.isDead() || player.getGameMode() != GameMode.SURVIVAL || player.hasPermission("acidrain.immune")
                || !isWet(player)) {
            return;
        }
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && !helmet.getType().isAir() && getConfig().getBoolean("helmet-protects", true)) {
            player.getInventory().setHelmet(wearOut(helmet));
        } else {
            player.damage(damage);
        }
    }

    /** Returns the helmet after one drop of acid, or null if it is broken. */
    static ItemStack wearOut(ItemStack helmet) {
        ItemStack worn = helmet.clone();
        ItemMeta meta = worn.getItemMeta();
        if (worn.getType().getMaxDurability() <= 0 || meta.isUnbreakable()
                || !(meta instanceof Damageable damageable)) {
            return worn;
        }
        damageable.setDamage(damageable.getDamage() + 1);
        worn.setItemMeta(meta);
        return damageable.getDamage() >= worn.getType().getMaxDurability() ? null : worn;
    }
}
