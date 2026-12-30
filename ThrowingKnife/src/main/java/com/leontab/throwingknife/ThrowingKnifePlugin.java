package com.leontab.throwingknife;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class ThrowingKnifePlugin extends JavaPlugin implements Listener {

    private SpecialItem knife;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "flying");
        knife = new SpecialItem(this, "throwingknife", Material.IRON_NUGGET, "Throwing knife", "Right-click to throw")
                .craftedFrom(4, " I ", " I ", " S ", Map.of('I', Material.IRON_INGOT, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return knife.give(sender, args);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || event.getHand() != EquipmentSlot.HAND
                || !knife.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Snowball flying = player.launchProjectile(Snowball.class, player.getLocation().getDirection().multiply(2));
        flying.setItem(knife.create(1));
        flying.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        if (player.getGameMode() != GameMode.CREATIVE) {
            event.getItem().setAmount(event.getItem().getAmount() - 1);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 0.7f, 1.6f);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLand(ProjectileHitEvent event) {
        Projectile flying = event.getEntity();
        if (!flying.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            return;
        }
        if (event.getHitEntity() instanceof LivingEntity victim) {
            Entity thrower = flying.getShooter() instanceof Entity entity ? entity : null;
            victim.damage(Math.max(0, getConfig().getDouble("damage", 5)), thrower);
        }
        flying.getWorld().dropItem(flying.getLocation(), knife.create(1));
    }
}
