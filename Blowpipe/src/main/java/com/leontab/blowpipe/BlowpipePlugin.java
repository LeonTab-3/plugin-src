package com.leontab.blowpipe;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Map;

public class BlowpipePlugin extends JavaPlugin {

    private SpecialItem pipe;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        pipe = new SpecialItem(this, "blowpipe", Material.BAMBOO, "Blowpipe", "Needs a cactus for every shot")
                .craftedFrom(1, "  B", " B ", "B  ", Map.of('B', Material.BAMBOO));
        new RightClick(this, pipe, getConfig().getDouble("cooldown", 2), this::shoot);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return pipe.give(sender, args);
    }

    private void shoot(Player player) {
        if (player.getGameMode() != GameMode.CREATIVE
                && !player.getInventory().removeItem(new ItemStack(Material.CACTUS)).isEmpty()) {
            player.sendMessage(ChatColor.RED + "You need a cactus as a dart.");
            return;
        }
        player.playSound(player.getLocation(), Sound.ENTITY_PUFFER_FISH_BLOW_OUT, 0.5f, 1.8f);
        LivingEntity victim = aim(player, Math.max(1, Math.min(60, getConfig().getInt("range", 20))));
        if (victim == null) {
            return;
        }
        int ticks = Math.max(1, Math.min(120, getConfig().getInt("seconds", 6))) * 20;
        victim.damage(1, player);
        victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, ticks, 3));
        victim.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, ticks, 0));
        victim.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, ticks, 1));
        if (victim instanceof Mob mob) {
            getServer().getScheduler().runTask(this, () -> mob.setTarget(null));
        }
        player.sendMessage(ChatColor.GREEN + "Hit!");
    }

    /** The first creature in the line of sight. Walls stop the dart. */
    static LivingEntity aim(Player player, int range) {
        Location place = player.getEyeLocation();
        Vector step = place.getDirection().normalize().multiply(0.5);
        for (int i = 0; i < range * 2; i++) {
            place.add(step);
            if (place.getBlock().getType().isSolid()) {
                return null;
            }
            for (Entity entity : place.getWorld().getNearbyEntities(place, 0.5, 1, 0.5)) {
                if (entity instanceof LivingEntity living && !entity.equals(player)
                        && !(entity instanceof ArmorStand)) {
                    return living;
                }
            }
        }
        return null;
    }
}
