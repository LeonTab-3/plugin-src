package com.leontab.mobeggs;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class MobEggsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    Material eggOf(EntityType type) {
        return getConfig().getStringList("never").stream().anyMatch(type.name()::equalsIgnoreCase) ? null
                : Material.getMaterial(type.name() + "_SPAWN_EGG");
    }

    double chance(int looting) {
        return Math.max(0, getConfig().getDouble("chance", 0.5)) * (1 + looting);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || event.getEntity() instanceof Player) {
            return;
        }
        Material egg = eggOf(event.getEntityType());
        int looting = killer.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOT_BONUS_MOBS);
        if (egg != null && ThreadLocalRandom.current().nextDouble(100) < chance(looting)) {
            event.getDrops().add(new ItemStack(egg));
            killer.sendMessage(ChatColor.GOLD + "A spawn egg! What a luck.");
        }
    }
}
