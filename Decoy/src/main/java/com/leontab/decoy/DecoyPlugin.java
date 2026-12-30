package com.leontab.decoy;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DecoyPlugin extends JavaPlugin implements Listener {

    private final Map<ArmorStand, UUID> decoys = new HashMap<>(); // With the owner
    private SpecialItem decoy;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        decoy = new SpecialItem(this, "decoy", Material.ARMOR_STAND, "Decoy", "Monsters like it more than you")
                .craftedFrom(1, " P ", " A ", " H ", Map.of('P', Material.CARVED_PUMPKIN, 'A', Material.ARMOR_STAND,
                        'H', Material.HAY_BLOCK));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> decoys.keySet().forEach(this::distract), 20, 20);
    }

    @Override
    public void onDisable() {
        decoys.keySet().forEach(Entity::remove);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return decoy.give(sender, args);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getHand() == EquipmentSlot.HAND
                && decoy.is(event.getItem()) && event.useItemInHand() != Event.Result.DENY) {
            event.setCancelled(true);
            Location place = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation().add(0.5, 0, 0.5);
            event.getItem().setAmount(event.getItem().getAmount() - 1);
            place(event.getPlayer(), place);
        }
    }

    ArmorStand place(Player player, Location place) {
        place.setYaw(player.getLocation().getYaw());
        ArmorStand stand = place.getWorld().spawn(place, ArmorStand.class, created -> {
            created.setCustomName(player.getName());
            created.setCustomNameVisible(true);
            created.setArms(true);
            created.setPersistent(false);
            // The armor is only a copy, so nobody may take it
            created.getEquipment().setHelmet(new ItemStack(Material.PLAYER_HEAD));
            created.getEquipment().setChestplate(new ItemStack(Material.LEATHER_CHESTPLATE));
            created.getEquipment().setLeggings(new ItemStack(Material.LEATHER_LEGGINGS));
            created.getEquipment().setBoots(new ItemStack(Material.LEATHER_BOOTS));
        });
        decoys.put(stand, player.getUniqueId());
        distract(stand);
        getServer().getScheduler().runTaskLater(this, () -> remove(stand),
                Math.max(1, Math.min(600, getConfig().getInt("seconds", 20))) * 20L);
        return stand;
    }

    private void remove(ArmorStand stand) {
        if (decoys.remove(stand) != null) {
            stand.getWorld().playSound(stand.getLocation(), Sound.ENTITY_ARMOR_STAND_BREAK, 1, 1);
            stand.remove();
        }
    }

    private void distract(ArmorStand stand) {
        double radius = Math.max(1, Math.min(64, getConfig().getDouble("radius", 16)));
        for (Entity entity : stand.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof Monster monster) {
                monster.setTarget(stand);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onArmor(PlayerArmorStandManipulateEvent event) {
        if (decoys.containsKey(event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    /** It would drop the armor when it breaks, so a hit only makes it disappear. */
    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageEvent event) {
        if (event.getEntity() instanceof ArmorStand stand && decoys.containsKey(stand)) {
            event.setCancelled(true);
            if (event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player) {
                remove(stand);
            }
        }
    }
}
