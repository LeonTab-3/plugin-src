package com.leontab.chickengifts;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Chicken;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ChickenGiftsPlugin extends JavaPlugin implements Listener {

    private final List<ItemStack> gifts = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String text : getConfig().getStringList("gifts")) {
            ItemStack item = Items.parse(this, text);
            if (item != null) {
                gifts.add(item);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onLay(EntityDropItemEvent event) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (event.getEntity() instanceof Chicken && event.getItemDrop().getItemStack().getType() == Material.EGG
                && !gifts.isEmpty() && random.nextDouble(100) < getConfig().getDouble("chance", 5)) {
            event.getItemDrop().setItemStack(gifts.get(random.nextInt(gifts.size())).clone());
            Location place = event.getEntity().getLocation();
            place.getWorld().playSound(place, Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 2);
        }
    }
}
