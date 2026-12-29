package org.example.gemplugin;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GemListener implements Listener {

    private final GemPlugin plugin;
    private final Map<UUID, Gem> playerGems = new HashMap<>();

    public GemListener(GemPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean hasChosenGem(Player player) {
        return getGem(player) != null;
    }

    public void savePlayerGem(Player player, Gem gem) {
        FileConfiguration config = plugin.getConfig();
        config.set("gems." + player.getUniqueId() + ".name", gem.getName());
        config.set("gems." + player.getUniqueId() + ".level", gem.getLevel());
        plugin.saveConfig();
        playerGems.put(player.getUniqueId(), gem);
    }

    public Gem loadPlayerGem(Player player) {
        FileConfiguration config = plugin.getConfig();
        if (config.contains("gems." + player.getUniqueId() + ".name")) {
            String gemName = config.getString("gems." + player.getUniqueId() + ".name");
            int level = config.getInt("gems." + player.getUniqueId() + ".level", 1);
            return new Gem(gemName, level);
        }
        return null;
    }

    public Gem getGem(Player player) {
        Gem gem = playerGems.get(player.getUniqueId());
        if (gem == null) {
            gem = loadPlayerGem(player);
            if (gem != null) {
                playerGems.put(player.getUniqueId(), gem);
            }
        }
        return gem; // null if the player has not chosen a gem yet
    }

    // Handle player joining the server
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Check if the player already has a gem (load it)
        if (!hasChosenGem(player)) {
            player.sendMessage("Welcome! Please choose a gem by typing /gem.");
        } else {
            Gem gem = getGem(player);
            player.sendMessage("Welcome back! You have the " + gem.getName() + ".");
        }
    }

    // Handle player death (and potentially gem upgrade)
    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player deadPlayer = event.getEntity();
        Player killer = deadPlayer.getKiller();

        if (killer == null || killer.equals(deadPlayer)) {
            return;
        }

        Gem gem = getGem(killer);
        if (gem != null) {
            // Give a Gem Upgrader (dropped on the ground if the inventory is full) and upgrade the killer's gem
            // Dead players lose what is in their inventory
            for (ItemStack rest : killer.isDead() ? Collections.singletonList(new ItemStack(Material.DIAMOND, 1))
                    : killer.getInventory().addItem(new ItemStack(Material.DIAMOND, 1)).values()) {
                killer.getWorld().dropItemNaturally(killer.getLocation(), rest);
            }
            gem.upgrade();
            savePlayerGem(killer, gem); // Save right away, so a server crash cannot lose the level
            killer.sendMessage("Your " + gem.getName() + " has been upgraded to Level " + gem.getLevel() + "!");
        }
    }

    // Handle player quitting the server (the gem is already saved)
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        playerGems.remove(event.getPlayer().getUniqueId()); // Remove from memory to free up space
    }
}
