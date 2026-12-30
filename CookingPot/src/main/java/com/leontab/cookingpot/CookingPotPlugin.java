package com.leontab.cookingpot;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CookingPotPlugin extends JavaPlugin implements Listener {

    static class Pot {
        final Set<Material> food = new HashSet<>();
        int seconds; // Since the last piece of food
        int bowls;
    }

    final Map<Block, Pot> pots = new HashMap<>();
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "stew");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tick, 20, 20);
    }

    private static boolean isHot(Block cauldron) {
        Material fire = cauldron.getRelative(BlockFace.DOWN).getType();
        return cauldron.getType() == Material.WATER_CAULDRON
                && (fire == Material.CAMPFIRE || fire == Material.SOUL_CAMPFIRE || fire == Material.FIRE);
    }

    private void tick() {
        for (Player player : getServer().getOnlinePlayers()) {
            for (Entity entity : player.getNearbyEntities(16, 8, 16)) {
                if (entity instanceof Item item && !item.isDead() && item.getItemStack().getType().isEdible()
                        && isHot(item.getLocation().getBlock())) {
                    add(item);
                }
            }
        }
        int needed = Math.max(1, getConfig().getInt("seconds", 10));
        pots.entrySet().removeIf(entry -> !isHot(entry.getKey()));
        pots.forEach((block, pot) -> {
            if (pot.bowls == 0 && ++pot.seconds >= needed && pot.food.size() >= 3) {
                pot.bowls = Math.max(1, getConfig().getInt("bowls", 4));
                block.getWorld().playSound(block.getLocation(), Sound.BLOCK_BREWING_STAND_BREW, 1, 1);
            }
        });
    }

    /** One piece of every kind is enough. */
    void add(Item item) {
        Pot pot = pots.computeIfAbsent(item.getLocation().getBlock(), block -> new Pot());
        ItemStack stack = item.getItemStack();
        if (pot.bowls > 0 || !pot.food.add(stack.getType())) {
            return;
        }
        pot.seconds = 0;
        if (stack.getAmount() > 1) {
            stack.setAmount(stack.getAmount() - 1);
            item.setItemStack(stack);
        } else {
            item.remove();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        Pot pot = event.getAction() == Action.RIGHT_CLICK_BLOCK ? pots.get(event.getClickedBlock()) : null;
        if (pot == null || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (pot.bowls == 0) {
            player.sendMessage(ChatColor.YELLOW + "" + pot.food.size() + " kinds of food are cooking."
                    + (pot.food.size() < 3 ? " Add more!" : ""));
        } else if (hand.getType() != Material.BOWL) {
            player.sendMessage(ChatColor.YELLOW + "The stew is ready. Take it with a bowl.");
        } else {
            player.getInventory().removeItem(new ItemStack(Material.BOWL));
            Items.give(player, stew(pot.food.size()));
            if (--pot.bowls == 0) {
                pots.remove(event.getClickedBlock());
                event.getClickedBlock().setType(Material.CAULDRON);
            }
        }
    }

    private ItemStack stew(int kinds) {
        ItemStack stew = Items.named(Material.RABBIT_STEW, ChatColor.GOLD + "Stew with " + kinds + " kinds of food");
        ItemMeta meta = stew.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, kinds);
        stew.setItemMeta(meta);
        return stew;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        ItemMeta meta = event.getItem().getItemMeta();
        Integer kinds = meta == null ? null : meta.getPersistentDataContainer().get(key, PersistentDataType.INTEGER);
        if (kinds != null) {
            Player player = event.getPlayer();
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 10, 0));
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Math.min(10, kinds) * 100, 0));
            if (kinds >= 5) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, kinds * 200, 0));
            }
        }
    }
}
