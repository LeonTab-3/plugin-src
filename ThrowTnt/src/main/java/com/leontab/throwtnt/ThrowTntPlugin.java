package com.leontab.throwtnt;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class ThrowTntPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key; // On thrown TNT
    private boolean breakBlocks;
    private double speed;
    private int cooldownTicks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "thrown");
        breakBlocks = getConfig().getBoolean("break-blocks", false);
        speed = Math.max(0.1, Math.min(3, getConfig().getDouble("speed", 1)));
        cooldownTicks = Math.max(0, Math.min(3600, getConfig().getInt("cooldown-seconds", 2))) * 20;
        getServer().getPluginManager().registerEvents(this, this);
    }

    // A click into the air counts as cancelled from the start, so this looks at the item instead
    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR || event.getMaterial() != Material.TNT
                || event.useItemInHand() == Event.Result.DENY || player.hasCooldown(Material.TNT)
                || !player.hasPermission("throwtnt.use")) {
            return;
        }
        Location eyes = player.getEyeLocation();
        TNTPrimed tnt = player.getWorld().spawn(eyes, TNTPrimed.class, primed -> {
            primed.setSource(player); // So that other plugins know who did it
            primed.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        });
        if (!tnt.isValid()) {
            return; // Another plugin does not want it here
        }
        tnt.setVelocity(eyes.getDirection().multiply(speed));
        player.setCooldown(Material.TNT, cooldownTicks);
        player.getWorld().playSound(eyes, Sound.ENTITY_TNT_PRIMED, 1, 1);
        if (player.getGameMode() != GameMode.CREATIVE) {
            ItemStack item = player.getInventory().getItem(event.getHand());
            item.setAmount(item.getAmount() - 1);
            player.getInventory().setItem(event.getHand(), item);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (!breakBlocks && event.getEntity().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            event.blockList().clear();
        }
    }
}
