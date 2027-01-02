package com.leontab.potionwars;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final int RADIUS = 12;
    private static final List<PotionType> TYPES = List.of(PotionType.INSTANT_DAMAGE, PotionType.INSTANT_DAMAGE,
            PotionType.INSTANT_DAMAGE, PotionType.POISON, PotionType.SLOWNESS, PotionType.WEAKNESS,
            PotionType.INSTANT_HEAL, PotionType.SPEED, PotionType.JUMP);

    private Location start;
    private int players; // At the start, so the places stay the same when somebody leaves

    Game(JavaPlugin plugin) {
        super(plugin, "Potion Wars", "potionwars", 2);
    }

    @Override
    void prepare() {
        players = points.size();
        start = sky();
        floor = start.getY() - 5;
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                int distance = x * x + z * z;
                if (distance <= RADIUS * RADIUS) {
                    change(start.getBlock().getRelative(x, 0, z), Material.PURPLE_TERRACOTTA);
                    boolean isEdge = distance > (RADIUS - 1) * (RADIUS - 1);
                    for (int y = 1; isEdge && y < 4; y++) {
                        change(start.getBlock().getRelative(x, y, z), Material.PURPLE_STAINED_GLASS);
                    }
                }
            }
        }
        // Some places to hide
        for (int[] pillar : new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}}) {
            change(start.clone().add(pillar[0], 1, pillar[1]), 1, 2, 1, Material.OBSIDIAN);
        }
    }

    @Override
    Location spawnOf(Player player) {
        int count = Math.max(1, players);
        double angle = Math.PI * 2 * numberOf(player) / count + 0.4;
        return start.clone().add(Math.cos(angle) * 8 + 0.5, 1, Math.sin(angle) * 8 + 0.5);
    }

    static ItemStack potion(PotionType type) {
        ItemStack item = new ItemStack(Material.SPLASH_POTION);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionData(new PotionData(type));
        item.setItemMeta(meta);
        return item;
    }

    @Override
    void equip(Player player) {
        player.getInventory().addItem(potion(PotionType.INSTANT_DAMAGE), potion(PotionType.INSTANT_HEAL));
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Throw your potions! New ones come soon.");
    }

    @Override
    void tick() {
        if (seconds % Math.max(1, plugin.getConfig().getInt("seconds-per-potion", 3)) == 0) {
            for (Player player : points.keySet()) {
                // Only the hotbar, so nobody saves up hundreds
                if (player.getInventory().firstEmpty() >= 0 && player.getInventory().firstEmpty() < 9) {
                    player.getInventory().addItem(potion(TYPES.get(ThreadLocalRandom.current().nextInt(TYPES.size()))));
                }
            }
        }
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        // Fists do nothing, poison and magic do
        return event.getCause() == EntityDamageEvent.DamageCause.MAGIC
                || event.getCause() == EntityDamageEvent.DamageCause.POISON;
    }

    @Override
    void died(Player victim, Player killer) {
        out(victim, victim.getName() + " is out.");
    }
}
