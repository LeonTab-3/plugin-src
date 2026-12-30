package com.leontab.coinrush;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final Map<Material, Integer> VALUES = Map.of(Material.GOLD_NUGGET, 1, Material.GOLD_INGOT, 3,
            Material.DIAMOND, 10);

    Game(JavaPlugin plugin) {
        super(plugin, "Coin Rush", "coinrush", 2);
    }

    @Override
    void equip(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100_000, 0));
    }

    @Override
    void tick() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int radius = Math.max(2, Math.min(64, plugin.getConfig().getInt("radius", 16)));
        for (int i = 0; i < Math.max(1, Math.min(20, plugin.getConfig().getInt("coins-per-second", 2))); i++) {
            int chance = random.nextInt(100);
            Location place = middle.clone().add(random.nextInt(-radius, radius + 1), 8,
                    random.nextInt(-radius, radius + 1));
            // Not inside of a wall
            for (int y = 0; y < 16 && place.getBlock().getType().isSolid(); y++) {
                place.add(0, 1, 0);
            }
            drop(place, chance < 75 ? Material.GOLD_NUGGET : chance < 96 ? Material.GOLD_INGOT : Material.DIAMOND);
        }
    }

    Item drop(Location place, Material coin) {
        ItemStack stack = new ItemStack(coin);
        ItemMeta meta = stack.getItemMeta();
        // So that two coins never become one stack
        meta.setDisplayName("Coin " + UUID.randomUUID());
        stack.setItemMeta(meta);
        return keep(place.getWorld().dropItem(place, stack));
    }

    /** The coins only count for players in the game, and nobody keeps them. */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCollect(EntityPickupItemEvent event) {
        ItemStack stack = event.getItem().getItemStack();
        boolean isCoin = stack.hasItemMeta() && stack.getItemMeta().getDisplayName().startsWith("Coin ")
                && VALUES.containsKey(stack.getType());
        if (!isRunning() || !isCoin) {
            return;
        }
        event.setCancelled(true);
        if (event.getEntity() instanceof Player player && points.containsKey(player)) {
            event.getItem().remove();
            points.merge(player, VALUES.get(stack.getType()), Integer::sum);
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1.5f);
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                    new TextComponent(ChatColor.GOLD + "" + points.get(player) + " coins"));
        }
    }
}
