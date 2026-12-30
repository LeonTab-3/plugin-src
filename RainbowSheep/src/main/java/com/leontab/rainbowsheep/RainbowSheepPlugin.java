package com.leontab.rainbowsheep;

import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public class RainbowSheepPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "rainbow");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                for (Entity entity : player.getNearbyEntities(24, 12, 24)) {
                    if (entity instanceof Sheep sheep && isRainbow(sheep)) {
                        sheep.setColor(next(sheep.getColor()));
                    }
                }
            }
        }, 20, 20);
    }

    static DyeColor next(DyeColor color) {
        DyeColor[] colors = DyeColor.values();
        return color == null ? colors[0] : colors[(color.ordinal() + 1) % colors.length];
    }

    boolean isRainbow(Sheep sheep) {
        return sheep.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    void makeRainbow(Sheep sheep) {
        sheep.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (event.getEntity() instanceof Sheep sheep && (reason == CreatureSpawnEvent.SpawnReason.NATURAL
                || reason == CreatureSpawnEvent.SpawnReason.BREEDING)
                && ThreadLocalRandom.current().nextDouble(100) < getConfig().getDouble("rainbow-chance", 1)) {
            makeRainbow(sheep);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        if (!(event.getEntity() instanceof Sheep sheep)) {
            return;
        }
        if (isRainbow(sheep)) {
            for (DyeColor color : DyeColor.values()) {
                sheep.getWorld().dropItemNaturally(sheep.getLocation(),
                        new ItemStack(Material.valueOf(color.name() + "_WOOL")));
            }
            return;
        }
        // The wool of this time still has the old color
        getServer().getScheduler().runTask(this, () -> sheep.setColor(
                DyeColor.values()[ThreadLocalRandom.current().nextInt(DyeColor.values().length)]));
    }
}
