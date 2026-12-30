package com.leontab.watergun;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowman;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class WaterGunPlugin extends JavaPlugin implements Listener {

    private SpecialItem gun;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "shots");
        gun = new SpecialItem(this, "watergun", Material.PRISMARINE_SHARD, "Water gun", "Right-click to shoot")
                .craftedFrom(1, "GGI", " W ", " I ", Map.of('G', Material.GLASS, 'I', Material.IRON_INGOT, 'W',
                        Material.WATER_BUCKET));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return gun.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (event.getHand() != EquipmentSlot.HAND || !gun.is(item) || event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        ItemMeta meta = item.getItemMeta();
        int most = Math.max(1, getConfig().getInt("shots", 30));
        int shots = meta.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, most);
        if (player.getEyeLocation().getBlock().getType() == Material.WATER
                || player.getLocation().getBlock().getType() == Material.WATER) {
            shots = most;
            player.playSound(player.getLocation(), Sound.ITEM_BUCKET_FILL, 1, 1);
        } else if (shots == 0) {
            player.sendMessage(ChatColor.RED + "The water gun is empty. Stand in water to fill it.");
            return;
        } else {
            shots--;
            shoot(player);
        }
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, shots);
        meta.setLore(List.of(ChatColor.AQUA + "" + shots + " of " + most + " shots"));
        item.setItemMeta(meta);
        player.getInventory().setItemInMainHand(item);
    }

    private void shoot(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_DOLPHIN_SPLASH, 0.6f, 1.6f);
        Vector step = player.getEyeLocation().getDirection().normalize().multiply(0.5);
        Location place = player.getEyeLocation();
        int range = Math.max(1, Math.min(50, getConfig().getInt("range", 12)));
        for (int i = 0; i < range * 2; i++) {
            place.add(step);
            Block block = place.getBlock();
            if (block.getType() == Material.FIRE || block.getType() == Material.SOUL_FIRE) {
                block.setType(Material.AIR);
            }
            if (block.getType().isSolid()) {
                return;
            }
            block.getWorld().playEffect(place, Effect.SMOKE, BlockFace.SELF);
            for (Entity entity : place.getWorld().getNearbyEntities(place, 0.6, 1, 0.6)) {
                if (entity instanceof LivingEntity living && !entity.equals(player)) {
                    hit(player, living, step);
                    return;
                }
            }
        }
    }

    private static void hit(Player player, LivingEntity living, Vector step) {
        living.setFireTicks(0);
        boolean hatesWater = living instanceof Enderman || living instanceof Blaze || living instanceof Snowman;
        if (hatesWater) {
            living.damage(3, player);
        }
        living.setVelocity(step.clone().multiply(1.2).setY(0.25));
    }
}
