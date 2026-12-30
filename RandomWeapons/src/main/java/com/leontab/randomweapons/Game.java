package com.leontab.randomweapons;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final List<Material> WEAPONS = List.of(Material.WOODEN_SWORD, Material.IRON_AXE,
            Material.DIAMOND_SWORD, Material.GOLDEN_HOE, Material.STICK, Material.NETHERITE_SHOVEL, Material.BOW,
            Material.CROSSBOW, Material.TRIDENT, Material.STONE_PICKAXE, Material.FISHING_ROD, Material.SALMON,
            Material.BLAZE_ROD, Material.LEAD);

    Game(JavaPlugin plugin) {
        super(plugin, "Random Weapons", "randomweapons", 2);
    }

    @Override
    void equip(Player player) {
        newWeapon(player);
        player.getInventory().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
    }

    void newWeapon(Player player) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Material type = WEAPONS.get(random.nextInt(WEAPONS.size()));
        ItemStack weapon = new ItemStack(type);
        // Harmless things are funny, because they push far away or burn
        if (type == Material.STICK || type == Material.SALMON || type == Material.LEAD) {
            weapon.addUnsafeEnchantment(Enchantment.KNOCKBACK, 4);
        } else if (type == Material.BLAZE_ROD) {
            weapon.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 2);
        } else if (type == Material.TRIDENT) {
            weapon.addUnsafeEnchantment(Enchantment.LOYALTY, 3);
        }
        player.getInventory().setItem(0, weapon);
        player.getInventory().setItem(8, new ItemStack(Material.ARROW, 16));
        player.getInventory().setHeldItemSlot(0);
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_IRON, 1, 1);
    }

    @Override
    void tick() {
        if (seconds % Math.max(3, plugin.getConfig().getInt("change-seconds", 20)) == 0) {
            points.keySet().forEach(this::newWeapon);
        }
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return true;
    }

    @Override
    void died(Player victim, Player killer) {
        if (killer != null) {
            say(ChatColor.RED + killer.getName() + " killed " + victim.getName() + ".");
            score(killer, 1, Math.max(1, plugin.getConfig().getInt("kills-to-win", 10)));
        }
    }
}
