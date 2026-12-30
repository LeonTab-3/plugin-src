package com.leontab.flamethrower;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Map;

public class FlamethrowerPlugin extends JavaPlugin {

    private SpecialItem thrower;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        thrower = new SpecialItem(this, "flamethrower", Material.BLAZE_POWDER, "Flamethrower", "Burns coal")
                .craftedFrom(1, "BBF", " II", " I ", Map.of('B', Material.BLAZE_ROD, 'F', Material.FIRE_CHARGE, 'I',
                        Material.IRON_INGOT));
        new RightClick(this, thrower, 0, this::burn);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return thrower.give(sender, args);
    }

    private static boolean takeFuel(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }
        return player.getInventory().removeItem(new ItemStack(Material.COAL)).isEmpty()
                || player.getInventory().removeItem(new ItemStack(Material.CHARCOAL)).isEmpty();
    }

    private void burn(Player player) {
        if (!takeFuel(player)) {
            player.sendMessage(ChatColor.RED + "You need coal.");
            return;
        }
        double range = Math.max(1, Math.min(20, getConfig().getDouble("range", 6)));
        int ticks = Math.max(0, Math.min(60, getConfig().getInt("seconds", 4))) * 20;
        Location eyes = player.getEyeLocation();
        Vector look = eyes.getDirection().normalize();
        for (double far = 1; far <= range; far += 0.5) {
            Location place = eyes.clone().add(look.clone().multiply(far));
            if (place.getBlock().getType().isSolid()) {
                if (getConfig().getBoolean("burn-blocks", false)) {
                    ignite(player, eyes.clone().add(look.clone().multiply(far - 0.5)).getBlock());
                }
                range = far;
                break;
            }
            place.getWorld().playEffect(place, Effect.MOBSPAWNER_FLAMES, 0);
        }
        player.getWorld().playSound(eyes, Sound.ITEM_FIRECHARGE_USE, 0.5f, 1.4f);
        for (Entity entity : player.getNearbyEntities(range, range, range)) {
            Vector way = entity.getLocation().toVector().subtract(player.getLocation().toVector());
            if (entity instanceof LivingEntity living && way.length() <= range && way.lengthSquared() > 0
                    && look.dot(way.normalize()) > 0.85) {
                living.damage(Math.max(0, getConfig().getDouble("damage", 2)), player);
                living.setFireTicks(Math.max(living.getFireTicks(), ticks));
            }
        }
    }

    private void ignite(Player player, Block block) {
        BlockIgniteEvent event = new BlockIgniteEvent(block, BlockIgniteEvent.IgniteCause.FIREBALL, player);
        getServer().getPluginManager().callEvent(event);
        if (block.getType().isAir() && !event.isCancelled()) {
            block.setType(Material.FIRE);
        }
    }
}
