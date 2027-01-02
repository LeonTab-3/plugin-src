package com.leontab.phoenixfeather;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;

public class PhoenixFeatherPlugin extends JavaPlugin implements Listener {

    private SpecialItem feather;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        feather = new SpecialItem(this, "phoenixfeather", Material.FEATHER, "Phoenix feather", "Saves you once")
                .craftedFrom(1, "BBB", "BFB", "BGB", Map.of('B', Material.BLAZE_POWDER, 'F', Material.FEATHER, 'G',
                        Material.GOLDEN_APPLE));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return feather.give(sender, args);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        // Falling into the void or /kill always ends the life
        if (!(event.getEntity() instanceof Player player) || event.getFinalDamage() < player.getHealth()
                || event.getCause() == EntityDamageEvent.DamageCause.VOID || event.getDamage() > 100_000) {
            return;
        }
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            ItemStack item = player.getInventory().getItem(slot);
            if (feather.is(item)) {
                // By its slot, because removeItem does not look into the other hand
                ItemStack rest = item.clone();
                rest.setAmount(item.getAmount() - 1);
                player.getInventory().setItem(slot, rest.getAmount() > 0 ? rest : null);
                event.setCancelled(true);
                rise(player);
                return;
            }
        }
    }

    private void rise(Player player) {
        player.setHealth(Math.max(1, Math.min(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue(),
                getConfig().getDouble("health", 10))));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 40, 4));
        double radius = Math.max(0, Math.min(30, getConfig().getDouble("radius", 5)));
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof LivingEntity) {
                entity.setFireTicks(100);
            }
        }
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1, 0.7f);
        player.sendMessage(ChatColor.GOLD + "The phoenix feather saved you.");
    }
}
