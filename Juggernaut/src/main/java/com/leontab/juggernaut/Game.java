package com.leontab.juggernaut;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    Player juggernaut;

    Game(JavaPlugin plugin) {
        super(plugin, "Juggernaut", "juggernaut", 2);
    }

    @Override
    void prepare() {
        juggernaut = List.copyOf(points.keySet()).get(ThreadLocalRandom.current().nextInt(points.size()));
        say(ChatColor.DARK_RED + juggernaut.getName() + " is the juggernaut!");
    }

    @Override
    void equip(Player player) {
        boolean isStrong = player.equals(juggernaut);
        PlayerInventory inventory = player.getInventory();
        inventory.setItem(0, new ItemStack(isStrong ? Material.DIAMOND_SWORD : Material.IRON_SWORD));
        inventory.setItem(1, new ItemStack(Material.BOW));
        inventory.setItem(8, new ItemStack(Material.ARROW, 16));
        inventory.setHelmet(new ItemStack(isStrong ? Material.DIAMOND_HELMET : Material.LEATHER_HELMET));
        inventory.setChestplate(new ItemStack(isStrong ? Material.DIAMOND_CHESTPLATE : Material.LEATHER_CHESTPLATE));
        inventory.setLeggings(new ItemStack(isStrong ? Material.DIAMOND_LEGGINGS : Material.LEATHER_LEGGINGS));
        inventory.setBoots(new ItemStack(isStrong ? Material.DIAMOND_BOOTS : Material.LEATHER_BOOTS));
        player.setGlowing(isStrong);
        if (isStrong) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 100_000, 0));
        }
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        // All small players are one team
        return attacker == null || attacker.equals(juggernaut) || victim.equals(juggernaut);
    }

    @Override
    void died(Player victim, Player killer) {
        int goal = Math.max(1, plugin.getConfig().getInt("points-to-win", 10));
        if (victim.equals(juggernaut)) {
            Player next = killer != null ? killer
                    : List.copyOf(points.keySet()).get(ThreadLocalRandom.current().nextInt(points.size()));
            if (killer != null && score(killer, 2, goal)) {
                return;
            }
            change(next);
        } else if (killer != null) {
            score(killer, 1, goal);
        }
    }

    private void change(Player next) {
        Player old = juggernaut;
        juggernaut = next;
        say(ChatColor.DARK_RED + next.getName() + " is the juggernaut now!");
        for (Player player : List.of(old, next)) {
            player.setGlowing(false);
            // Dead players get their things after the respawn
            if (points.containsKey(player) && !player.isDead()) {
                player.getInventory().clear();
                heal(player);
                equip(player);
            }
        }
    }

    @Override
    void out(Player player, String text) {
        player.setGlowing(false);
        super.out(player, text);
        if (isRunning() && player.equals(juggernaut)) {
            change(points.keySet().iterator().next());
        }
    }

    @Override
    void end() {
        if (juggernaut != null) {
            juggernaut.setGlowing(false);
        }
        super.end();
    }
}
