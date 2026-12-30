package com.leontab.animalnames;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class AnimalNamesPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "story");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static String nameOf(Entity entity) {
        return entity.getCustomName() == null ? "a wild " + entity.getType().name().toLowerCase(Locale.ROOT)
                : ChatColor.stripColor(entity.getCustomName());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        List<String> names = getConfig().getStringList("names");
        if (names.isEmpty()) {
            return;
        }
        LivingEntity baby = event.getEntity();
        String name = names.get(ThreadLocalRandom.current().nextInt(names.size()));
        baby.setCustomName(name);
        baby.setCustomNameVisible(getConfig().getBoolean("always-visible", false));
        baby.getPersistentDataContainer().set(key, PersistentDataType.STRING, LocalDate.now().toEpochDay() + ";"
                + nameOf(event.getMother()) + " and " + nameOf(event.getFather()));
        if (event.getBreeder() instanceof Player player) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Say hello to " + name + "!");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        String story = event.getRightClicked().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (story == null || !player.isSneaking() || event.getHand() != EquipmentSlot.HAND
                || !player.getInventory().getItemInMainHand().getType().isAir()) {
            return;
        }
        String[] parts = story.split(";", 2);
        long days = LocalDate.now().toEpochDay() - Long.parseLong(parts[0]);
        player.sendMessage(ChatColor.LIGHT_PURPLE + nameOf(event.getRightClicked()) + " is " + days
                + " days old. The parents are " + parts[1] + ".");
    }
}
