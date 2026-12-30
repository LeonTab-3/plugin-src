package com.leontab.swapstick;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class SwapStickPlugin extends JavaPlugin implements Listener {

    private SpecialItem stick;
    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("wait-seconds", 8));
        stick = new SpecialItem(this, "swapstick", Material.STICK, "Swap stick", "Hit someone to swap places")
                .craftedFrom(1, " P ", " S ", " P ", Map.of('P', Material.ENDER_PEARL, 'S', Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return stick.give(sender, args);
    }

    // Other plugins that forbid fights come first
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity other)
                || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !stick.is(player.getInventory().getItemInMainHand())) {
            return;
        }
        event.setCancelled(true);
        if (!cooldown.use(player)) {
            return;
        }
        player.leaveVehicle();
        other.leaveVehicle();
        Location mine = player.getLocation();
        Location theirs = other.getLocation();
        player.teleport(theirs);
        other.teleport(mine);
        player.getWorld().playSound(mine, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
        player.getWorld().playSound(theirs, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
    }
}
