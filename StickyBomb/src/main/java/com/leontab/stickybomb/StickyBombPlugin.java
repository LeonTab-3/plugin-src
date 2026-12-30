package com.leontab.stickybomb;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class StickyBombPlugin extends JavaPlugin {

    private SpecialItem bomb;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bomb = new SpecialItem(this, "stickybomb", Material.SNOWBALL, "Sticky bomb", "Sticks to everything")
                .craftedFrom(2, " S ", "STS", " S ", Map.of('S', Material.SLIME_BALL, 'T', Material.TNT));
        new Thrown(this, bomb, this::stick);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bomb.give(sender, args);
    }

    void stick(Location place, Player player) {
        // Whoever stands right there carries it along
        LivingEntity victim = null;
        for (Entity entity : place.getWorld().getNearbyEntities(place, 1, 2, 1)) {
            if (entity instanceof LivingEntity living && !entity.equals(player) && !(entity instanceof ArmorStand)) {
                victim = living;
            }
        }
        if (victim instanceof Player other) {
            other.sendMessage(ChatColor.RED + "A bomb sticks to you!");
        }
        int seconds = Math.max(1, Math.min(30, getConfig().getInt("seconds", 3)));
        LivingEntity carrier = victim;
        for (int second = 0; second < seconds; second++) {
            float pitch = 0.8f + second * 0.3f;
            getServer().getScheduler().runTaskLater(this, () -> {
                Location now = where(place, carrier);
                now.getWorld().playSound(now, Sound.BLOCK_NOTE_BLOCK_HAT, 1, Math.min(2, pitch));
            }, second * 20L);
        }
        getServer().getScheduler().runTaskLater(this, () -> {
            float power = (float) Math.max(0, Math.min(8, getConfig().getDouble("power", 3)));
            Location now = where(place, carrier);
            now.getWorld().createExplosion(now, power, false, getConfig().getBoolean("break-blocks", false), player);
        }, seconds * 20L);
    }

    static Location where(Location place, LivingEntity carrier) {
        return carrier != null && carrier.isValid() ? carrier.getLocation() : place;
    }
}
