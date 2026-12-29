package org.example.battlepass;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SpiderKillListener implements Listener {
    private static final String PERMISSION = "spiderability.spiderhack";

    private final NamespacedKey killsKey;
    private final int requiredKills;
    // Players who can fly because of this plugin (not because of creative mode or another plugin)
    private final Set<UUID> flightGranted = new HashSet<>();

    public SpiderKillListener(SpiderAbilityPlugin plugin) {
        this.killsKey = new NamespacedKey(plugin, "spider_kills");
        this.requiredKills = Math.max(1, plugin.getConfig().getInt("required-kills", 2000));
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getType() != EntityType.SPIDER) {
            return;
        }
        Player player = event.getEntity().getKiller();
        if (player == null) {
            return;
        }

        // Stored on the player, so the progress survives relogs and restarts
        int kills = getKills(player) + 1;
        player.getPersistentDataContainer().set(killsKey, PersistentDataType.INTEGER, kills);
        player.sendMessage("You have killed " + kills + " spiders.");

        if (kills == requiredKills) {
            player.sendMessage("Congratulations! You have unlocked the Spiderhack ability.");
            if (Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getUniqueId() + " permission set " + PERMISSION + " true");
            }
        }
    }

    private int getKills(Player player) {
        Integer kills = player.getPersistentDataContainer().get(killsKey, PersistentDataType.INTEGER);
        return kills == null ? 0 : kills;
    }

    private boolean hasAbility(Player player) {
        return player.hasPermission(PERMISSION) || getKills(player) >= requiredKills;
    }

    // Lets players with the ability fly as long as they carry string
    public void updateFlight() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getGameMode() != GameMode.SURVIVAL && player.getGameMode() != GameMode.ADVENTURE) {
                flightGranted.remove(player.getUniqueId());
                continue;
            }

            boolean mayFly = hasAbility(player) && player.getInventory().contains(Material.STRING);
            if (!mayFly) {
                revokeFlight(player);
            } else if (!player.getAllowFlight()) {
                player.setAllowFlight(true);
                flightGranted.add(player.getUniqueId());
            }
        }
    }

    private void revokeFlight(Player player) {
        if (flightGranted.remove(player.getUniqueId())) {
            player.setFlying(false);
            player.setAllowFlight(false);
        }
    }

    public void revokeAllFlight() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            revokeFlight(player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        revokeFlight(event.getPlayer());
    }
}
