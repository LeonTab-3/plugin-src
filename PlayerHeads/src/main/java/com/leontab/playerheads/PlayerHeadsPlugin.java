package com.leontab.playerheads;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class PlayerHeadsPlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)
                || random.nextDouble() * 100 >= getConfig().getDouble("chance", 25)) {
            return;
        }
        // Dropped directly and not added to the drops of the event.
        // Otherwise the DeathChest plugin would lock the trophy away in the chest of the victim.
        victim.getWorld().dropItemNaturally(victim.getLocation(), createHead(victim, killer));
    }

    ItemStack createHead(Player victim, Player killer) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(victim);
        meta.setDisplayName(ChatColor.YELLOW + "Head of " + victim.getName());
        meta.setLore(List.of(ChatColor.GRAY + "Killed by " + killer.getName() + " on " + LocalDate.now()));
        head.setItemMeta(meta);
        return head;
    }
}
