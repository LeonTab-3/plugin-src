package com.leontab.combatlog;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CombatLogPlugin extends JavaPlugin implements Listener {

    private static class Fight {
        final BossBar bar;
        UUID opponent;
        String opponentName;
        int secondsLeft;

        Fight(BossBar bar) {
            this.bar = bar;
        }
    }

    private final Map<UUID, Fight> fights = new HashMap<>();
    private final Set<String> blockedCommands = new HashSet<>();
    private int combatSeconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        combatSeconds = Math.max(1, getConfig().getInt("combat-seconds", 15));
        for (String command : getConfig().getStringList("blocked-commands")) {
            blockedCommands.add(command.toLowerCase(Locale.ROOT));
        }

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    @Override
    public void onDisable() {
        fights.values().forEach(fight -> fight.bar.removeAll());
        fights.clear();
    }

    boolean isFighting(Player player) {
        return fights.containsKey(player.getUniqueId());
    }

    // MONITOR, so that hits blocked by other plugins, such as in a safe zone, do not count
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        Player attacker = findAttacker(event.getDamager());
        if (attacker == null || attacker.equals(victim)) {
            return;
        }
        startFight(attacker, victim);
        startFight(victim, attacker);
    }

    private Player findAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    private void startFight(Player player, Player opponent) {
        Fight fight = fights.get(player.getUniqueId());
        if (fight == null) {
            fight = new Fight(Bukkit.createBossBar("", BarColor.RED, BarStyle.SOLID));
            fight.bar.addPlayer(player);
            fights.put(player.getUniqueId(), fight);
            player.sendMessage(ChatColor.RED + "You are in combat. If you log out now, you die!");
        }
        fight.opponent = opponent.getUniqueId();
        fight.opponentName = opponent.getName();
        fight.secondsLeft = combatSeconds;
        updateBar(fight);
    }

    private void updateBar(Fight fight) {
        fight.bar.setTitle(ChatColor.RED + "In combat: " + fight.secondsLeft + "s");
        fight.bar.setProgress((double) fight.secondsLeft / combatSeconds);
    }

    private void countDown() {
        for (Map.Entry<UUID, Fight> entry : new ArrayList<>(fights.entrySet())) {
            Fight fight = entry.getValue();
            fight.secondsLeft--;
            if (fight.secondsLeft > 0) {
                updateBar(fight);
            } else {
                endFight(entry.getKey());
            }
        }
    }

    private void endFight(UUID playerId) {
        Fight fight = fights.remove(playerId);
        if (fight == null) {
            return;
        }
        fight.bar.removeAll();
        Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            player.sendMessage(ChatColor.GREEN + "You are no longer in combat.");
        }
    }

    // The fight is over for the winner too, unless somebody else hit them last
    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        UUID dead = event.getEntity().getUniqueId();
        List<UUID> over = new ArrayList<>();
        fights.forEach((playerId, fight) -> {
            if (playerId.equals(dead) || dead.equals(fight.opponent)) {
                over.add(playerId);
            }
        });
        over.forEach(this::endFight);
    }

    // Being kicked is not the player's choice, so it costs nothing
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        endFight(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Fight fight = fights.remove(player.getUniqueId());
        if (fight == null) {
            return;
        }
        fight.bar.removeAll();
        if (player.isDead()) {
            return;
        }
        player.setHealth(0); // Drops the items like any other death
        Bukkit.broadcastMessage(ChatColor.RED + player.getName() + " logged out while fighting "
                + fight.opponentName + " and died.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!isFighting(player) || player.hasPermission("combatlog.bypass")) {
            return;
        }
        String command = event.getMessage().substring(1).trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
        // "/essentials:home" is the same command as "/home"
        command = command.substring(command.indexOf(':') + 1);
        if (blockedCommands.contains(command)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You cannot use /" + command + " during a fight.");
        }
    }
}
