package com.leontab.vampiresword;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class VampireSwordPlugin extends JavaPlugin implements Listener {

    private SpecialItem sword;
    private double share;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        share = Math.max(0, Math.min(100, getConfig().getDouble("percent", 20))) / 100;
        sword = new SpecialItem(this, "vampiresword", Material.NETHERITE_SWORD, "Vampire sword",
                "Heals you with every hit").craftedFrom(1, " T ", "ESE", " T ", Map.of('T', Material.GHAST_TEAR, 'E',
                Material.FERMENTED_SPIDER_EYE, 'S', Material.NETHERITE_SWORD));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return sword.give(sender, args);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity enemy)
                || enemy instanceof ArmorStand || !sword.is(player.getInventory().getItemInMainHand())
                || player.isDead()) {
            return;
        }
        // Nobody can take more than the enemy still has
        double healed = Math.min(event.getFinalDamage(), enemy.getHealth()) * share;
        double max = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        player.setHealth(Math.min(max, player.getHealth() + healed));
    }
}
