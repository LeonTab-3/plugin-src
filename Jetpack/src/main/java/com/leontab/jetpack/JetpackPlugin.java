package com.leontab.jetpack;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

public class JetpackPlugin extends JavaPlugin implements Listener {

    private static final int STEP_TICKS = 2;

    private final Map<UUID, Integer> fuel = new HashMap<>(); // Ticks that are left
    private SpecialItem jetpack;
    private int coalTicks;
    private double power;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        coalTicks = Math.max(1, getConfig().getInt("seconds-per-coal", 8)) * 20;
        power = Math.max(0.1, Math.min(1.5, getConfig().getDouble("power", 0.4)));
        jetpack = new SpecialItem(this, "jetpack", Material.IRON_CHESTPLATE, "Jetpack", "Sneak in the air to fly up",
                "Burns coal from your inventory").craftedFrom(1, "III", "ICI", "BRB", Map.of('I', Material.IRON_INGOT,
                'C', Material.IRON_CHESTPLATE, 'B', Material.BLAZE_POWDER, 'R', Material.REDSTONE_BLOCK));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::fly), STEP_TICKS,
                STEP_TICKS);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return jetpack.give(sender, args);
    }

    private void fly(Player player) {
        if (!player.isSneaking() || player.isOnGround() || player.isFlying() || player.isInsideVehicle()
                || !jetpack.is(player.getInventory().getChestplate()) || !burn(player)) {
            return;
        }
        Vector speed = player.getVelocity();
        Vector ahead = player.getLocation().getDirection().setY(0).multiply(0.05);
        player.setVelocity(speed.add(ahead).setY(Math.min(power, speed.getY() + 0.2)));
        player.setFallDistance(0);
        player.getWorld().playEffect(player.getLocation(), Effect.SMOKE, 4);
    }

    private boolean burn(Player player) {
        int left = fuel.getOrDefault(player.getUniqueId(), 0);
        if (left <= 0) {
            Material coal = Stream.of(Material.COAL, Material.CHARCOAL).filter(player.getInventory()::contains)
                    .findFirst().orElse(null);
            if (coal == null) {
                return false;
            }
            player.getInventory().removeItem(new ItemStack(coal));
            left = coalTicks;
        }
        fuel.put(player.getUniqueId(), left - STEP_TICKS);
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        fuel.remove(event.getPlayer().getUniqueId());
    }
}
