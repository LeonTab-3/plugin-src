package com.leontab.pvptoggle;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PvpTogglePlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Long> lastFight = new HashMap<>();
    private NamespacedKey pvpKey;
    private boolean defaultValue;
    private long combatMillis;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        pvpKey = new NamespacedKey(this, "pvp");
        defaultValue = getConfig().getBoolean("default", true);
        combatMillis = Math.max(0, getConfig().getLong("combat-seconds", 30)) * 1000;
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean hasPvp(Player player) {
        Byte value = player.getPersistentDataContainer().get(pvpKey, PersistentDataType.BYTE);
        return value == null ? defaultValue : value == 1;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can fight.");
            return true;
        }
        boolean enable = !hasPvp(player);
        Long fight = lastFight.get(player.getUniqueId());
        long left = fight == null ? 0 : fight + combatMillis - clock.millis();
        if (!enable && left > 0) {
            player.sendMessage(ChatColor.RED + "You just fought. Wait " + (left + 999) / 1000 + " more seconds.");
            return true;
        }
        player.getPersistentDataContainer().set(pvpKey, PersistentDataType.BYTE, (byte) (enable ? 1 : 0));
        player.sendMessage(enable ? ChatColor.RED + "PvP is on. Other players can attack you now."
                : ChatColor.GREEN + "PvP is off. Nobody can attack you, and you cannot attack anybody.");
        return true;
    }

    private static Player attackerOf(Entity damager) {
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        if (damager instanceof TNTPrimed tnt && tnt.getSource() instanceof Player source) {
            return source;
        }
        if (damager instanceof AreaEffectCloud cloud && cloud.getSource() instanceof Player source) {
            return source;
        }
        return damager instanceof Player player ? player : null;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Player attacker = attackerOf(event.getDamager());
        if (attacker == null || !(event.getEntity() instanceof Player victim) || attacker.equals(victim)) {
            return;
        }
        if (!hasPvp(attacker)) {
            event.setCancelled(true);
            attacker.sendMessage(ChatColor.RED + "Your PvP is off. Turn it on with /pvp.");
        } else if (!hasPvp(victim)) {
            event.setCancelled(true);
            attacker.sendMessage(ChatColor.RED + victim.getName() + " does not want to fight.");
        }
    }

    // Late, so that hits other plugins forbid do not count as a fight
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFight(EntityDamageByEntityEvent event) {
        Player attacker = attackerOf(event.getDamager());
        if (attacker != null && event.getEntity() instanceof Player victim && !attacker.equals(victim)) {
            lastFight.put(attacker.getUniqueId(), clock.millis());
            lastFight.put(victim.getUniqueId(), clock.millis());
        }
    }

    // Rejoining must not end the waiting time, so only old fights are forgotten
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastFight.values().removeIf(time -> time + combatMillis <= clock.millis());
    }
}
