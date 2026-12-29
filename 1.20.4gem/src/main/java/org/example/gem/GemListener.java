package org.example.gem;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * Stores the gem on the player itself, so it survives relogs and restarts.
 */
public class GemListener implements Listener {
    private final NamespacedKey nameKey;
    private final NamespacedKey levelKey;

    public GemListener(GemPlugin plugin) {
        this.nameKey = new NamespacedKey(plugin, "gem_name");
        this.levelKey = new NamespacedKey(plugin, "gem_level");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Gem gem = getGem(player);

        if (gem == null) {
            player.sendMessage("Welcome! Please choose a gem by typing /gem.");
        } else {
            player.sendMessage("Welcome back! You have the " + gem.getName() + ".");
        }
    }

    // Killing another player upgrades the killer's gem
    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || killer.equals(event.getEntity())) {
            return;
        }

        Gem gem = getGem(killer);
        if (gem != null && gem.upgrade()) {
            saveGem(killer, gem);
            killer.sendMessage("Your " + gem.getName() + " has been upgraded to Level " + gem.getLevel() + "!");
        }
    }

    // Returns null if the player has not chosen a gem yet
    public Gem getGem(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        String name = data.get(nameKey, PersistentDataType.STRING);
        if (name == null) {
            return null;
        }
        Integer level = data.get(levelKey, PersistentDataType.INTEGER);
        return new Gem(name, level == null ? 1 : level);
    }

    public void saveGem(Player player, Gem gem) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(nameKey, PersistentDataType.STRING, gem.getName());
        data.set(levelKey, PersistentDataType.INTEGER, gem.getLevel());
    }
}
