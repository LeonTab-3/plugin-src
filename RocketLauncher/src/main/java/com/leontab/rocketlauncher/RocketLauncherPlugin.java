package com.leontab.rocketlauncher;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class RocketLauncherPlugin extends JavaPlugin implements Listener {

    private SpecialItem launcher;
    private NamespacedKey key;
    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "rocket");
        cooldown = new Cooldown(getConfig().getDouble("cooldown", 2));
        launcher = new SpecialItem(this, "rocketlauncher", Material.IRON_HORSE_ARMOR, "Rocket launcher",
                "Needs firework rockets").craftedFrom(1, "   ", "ICI", " T ", Map.of('I', Material.IRON_BLOCK, 'C',
                Material.CROSSBOW, 'T', Material.TNT));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return launcher.give(sender, args);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || event.getHand() != EquipmentSlot.HAND
                || !launcher.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        if (player.getGameMode() != GameMode.CREATIVE
                && !player.getInventory().contains(Material.FIREWORK_ROCKET)) {
            player.sendMessage(ChatColor.RED + "You need a firework rocket.");
            return;
        }
        if (!cooldown.use(player)) {
            return;
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            int slot = player.getInventory().first(Material.FIREWORK_ROCKET);
            ItemStack rockets = player.getInventory().getItem(slot);
            rockets.setAmount(rockets.getAmount() - 1);
            player.getInventory().setItem(slot, rockets);
        }
        Snowball rocket = player.launchProjectile(Snowball.class, player.getLocation().getDirection().multiply(2.5));
        rocket.setItem(new ItemStack(Material.FIREWORK_ROCKET));
        rocket.setGravity(false);
        rocket.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1, 0.8f);
        // Without gravity it would fly forever
        getServer().getScheduler().runTaskLater(this, rocket::remove, 100);
    }

    @EventHandler
    public void onLand(ProjectileHitEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            Entity shooter = event.getEntity().getShooter() instanceof Entity entity ? entity : null;
            Location place = placeOf(event);
            place.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, place, 3);
            place.getWorld().playSound(place, Sound.ENTITY_GENERIC_EXPLODE, 1, 1.2f);
            explode(place, shooter);
        }
    }

    /** The rocket itself is still some blocks away when this event comes, because it is so fast. */
    private static Location placeOf(ProjectileHitEvent event) {
        if (event.getHitEntity() != null) {
            return event.getHitEntity().getLocation();
        }
        Block block = event.getHitBlock();
        BlockFace side = event.getHitBlockFace();
        return block == null || side == null ? event.getEntity().getLocation()
                : block.getRelative(side).getLocation().add(0.5, 0.5, 0.5);
    }

    /** Full damage in the middle and less further away. */
    void explode(Location place, Entity shooter) {
        double radius = Math.max(0.5, Math.min(20, getConfig().getDouble("radius", 3)));
        double damage = Math.max(0, getConfig().getDouble("damage", 8));
        for (Entity entity : place.getWorld().getNearbyEntities(place, radius, radius, radius)) {
            double distance = entity.getLocation().distance(place);
            if (entity instanceof LivingEntity victim && distance < radius) {
                victim.damage(damage * (1 - distance / radius), shooter);
            }
        }
    }
}
