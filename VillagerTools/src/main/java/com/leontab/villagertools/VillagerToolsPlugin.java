package com.leontab.villagertools;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class VillagerToolsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "still");
        getServer().getPluginManager().registerEvents(this, this);
    }

    static String describe(Villager villager) {
        long left = villager.getRecipes().stream().filter(recipe -> recipe.getUses() < recipe.getMaxUses()).count();
        return ChatColor.GOLD + villager.getProfession().name().toLowerCase(Locale.ROOT) + ChatColor.WHITE + ", level "
                + villager.getVillagerLevel() + ", " + left + " of " + villager.getRecipes().size()
                + " trades are open. " + ChatColor.GRAY + "It restocked " + villager.getRestocksToday()
                + " times today.";
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Villager villager) || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.LEAD && !villager.isLeashed()) {
            event.setCancelled(true);
            if (villager.setLeashHolder(player) && player.getGameMode() != GameMode.CREATIVE) {
                item.setAmount(item.getAmount() - 1);
            }
        } else if (item.getType() == Material.LILY_PAD) {
            event.setCancelled(true);
            boolean stays = toggle(villager);
            player.sendMessage(ChatColor.GREEN + (stays ? "It stays here now." : "It walks around again."));
        } else if (item.getType().isAir() && player.isSneaking()) {
            event.setCancelled(true);
            player.sendMessage(describe(villager));
        }
    }

    /** Without speed it can still trade, sleep and work, unlike a villager without AI. */
    boolean toggle(Villager villager) {
        AttributeInstance speed = villager.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED);
        boolean stays = !villager.getPersistentDataContainer().has(key, PersistentDataType.DOUBLE);
        if (stays) {
            villager.getPersistentDataContainer().set(key, PersistentDataType.DOUBLE, speed.getBaseValue());
            speed.setBaseValue(0);
        } else {
            speed.setBaseValue(villager.getPersistentDataContainer().get(key, PersistentDataType.DOUBLE));
            villager.getPersistentDataContainer().remove(key);
        }
        return stays;
    }
}
