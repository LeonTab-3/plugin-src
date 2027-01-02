package com.leontab.healingtotem;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HealingTotemPlugin extends JavaPlugin implements Listener {

    private SpecialItem totem;
    private final Set<ArmorStand> standing = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        totem = new SpecialItem(this, "healingtotem", Material.NETHER_STAR, "Healing totem", "Heals everybody near it")
                .craftedFrom(1, "GTG", " G ", " F ", Map.of('G', Material.GOLD_INGOT, 'T', Material.GHAST_TEAR, 'F',
                        Material.OAK_FENCE));
        new RightClick(this, totem, 1, player -> {
            // The one in the hand, also if somebody gave it another name
            ItemStack hand = player.getInventory().getItemInMainHand();
            hand.setAmount(hand.getAmount() - 1);
            player.getInventory().setItemInMainHand(hand.getAmount() > 0 ? hand : null);
            place(player.getLocation());
        });
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        standing.forEach(Entity::remove);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return totem.give(sender, args);
    }

    /** Nobody takes the gold block. */
    @EventHandler
    public void onTake(PlayerArmorStandManipulateEvent event) {
        if (standing.contains(event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    void place(Location place) {
        ArmorStand stand = place.getWorld().spawn(place, ArmorStand.class);
        stand.setPersistent(false);
        stand.setInvulnerable(true);
        stand.setGravity(false);
        stand.setSmall(true);
        stand.setCustomName(ChatColor.GREEN + "Healing totem");
        stand.setCustomNameVisible(true);
        stand.getEquipment().setHelmet(new ItemStack(Material.GOLD_BLOCK));
        standing.add(stand);
        place.getWorld().playSound(place, Sound.ITEM_TOTEM_USE, 0.5f, 1.5f);
        tick(stand, Math.max(1, Math.min(600, getConfig().getInt("seconds", 30))));
    }

    private void tick(ArmorStand stand, int secondsLeft) {
        if (secondsLeft == 0) {
            stand.remove();
            standing.remove(stand);
            return;
        }
        double radius = Math.max(1, Math.min(30, getConfig().getDouble("radius", 6)));
        double heals = Math.max(0, getConfig().getDouble("heals", 1));
        for (Entity entity : stand.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof Player player && !player.isDead()) {
                double most = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
                player.setHealth(Math.min(most, player.getHealth() + heals));
            }
        }
        getServer().getScheduler().runTaskLater(this, () -> tick(stand, secondsLeft - 1), 20);
    }
}
