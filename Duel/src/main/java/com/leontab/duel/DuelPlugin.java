package com.leontab.duel;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class DuelPlugin extends JavaPlugin implements Listener {

    private record Request(UUID from, UUID to) {
    }

    private final Map<Request, Long> requests = new HashMap<>(); // Value: when it expires
    private final Map<UUID, Duel> duels = new HashMap<>(); // Both players point to the same duel
    private long requestMillis;
    private int countdownSeconds;
    private int maxSeconds;
    private double radius;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        requestMillis = Math.max(5, getConfig().getLong("request-seconds", 60)) * 1000;
        countdownSeconds = Math.max(0, getConfig().getInt("countdown-seconds", 5));
        maxSeconds = Math.max(1, getConfig().getInt("max-minutes", 5)) * 60;
        radius = Math.max(5, getConfig().getDouble("radius", 40));

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::tickDuels, 20, 20);
    }

    boolean isDueling(Player player) {
        return duels.containsKey(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can fight a duel.");
            return true;
        }
        if (args.length == 1) {
            challenge(player, args[0]);
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("accept")) {
            accept(player, args[1]);
            return true;
        }
        return false;
    }

    private void challenge(Player player, String targetName) {
        Player target = Bukkit.getPlayerExact(targetName);
        String problem = findProblem(player, target, targetName);
        if (problem != null) {
            player.sendMessage(ChatColor.RED + problem);
            return;
        }
        long now = System.currentTimeMillis();
        requests.values().removeIf(end -> end <= now);
        requests.put(new Request(player.getUniqueId(), target.getUniqueId()), now + requestMillis);

        player.sendMessage(ChatColor.GREEN + "You challenged " + target.getName() + ".");
        target.sendMessage(ChatColor.GOLD + player.getName() + " challenges you to a duel! Type /duel accept "
                + player.getName() + " within " + requestMillis / 1000 + " seconds.");
    }

    private void accept(Player player, String challengerName) {
        Player challenger = Bukkit.getPlayerExact(challengerName);
        String problem = findProblem(player, challenger, challengerName);
        if (problem != null) {
            player.sendMessage(ChatColor.RED + problem);
            return;
        }
        Long end = requests.remove(new Request(challenger.getUniqueId(), player.getUniqueId()));
        if (end == null || end <= System.currentTimeMillis()) {
            player.sendMessage(ChatColor.RED + challenger.getName() + " has not challenged you.");
            return;
        }

        Duel duel = new Duel(challenger, player, countdownSeconds, maxSeconds);
        duels.put(challenger.getUniqueId(), duel);
        duels.put(player.getUniqueId(), duel);
        tell(duel, ChatColor.GOLD + "The duel begins in " + countdownSeconds + " seconds. Nobody loses items.");
    }

    private String findProblem(Player player, Player other, String otherName) {
        if (other == null) {
            return otherName + " is not online.";
        }
        if (other.equals(player)) {
            return "You cannot fight yourself.";
        }
        if (isDueling(player) || isDueling(other)) {
            return "One of you is already in a duel.";
        }
        if (player.isDead() || other.isDead()) {
            return "You both have to be alive.";
        }
        if (isTooFar(player.getLocation(), other.getLocation())) {
            return "You are too far away from each other.";
        }
        return null;
    }

    private boolean isTooFar(Location a, Location b) {
        return !a.getWorld().equals(b.getWorld()) || a.distanceSquared(b) > radius * radius;
    }

    private void tickDuels() {
        for (Duel duel : new HashSet<>(duels.values())) {
            if (!duel.hasStarted()) {
                duel.countdown--;
                tell(duel, ChatColor.YELLOW + (duel.hasStarted() ? "Fight!" : duel.countdown + "..."));
            } else if (--duel.secondsLeft <= 0) {
                finish(duel);
                tell(duel, ChatColor.GRAY + "Time is up. The duel ends in a draw.");
                continue;
            }

            if (isTooFar(duel.start, duel.first.getLocation())) {
                win(duel, duel.second);
            } else if (isTooFar(duel.start, duel.second.getLocation())) {
                win(duel, duel.first);
            }
        }
    }

    private void tell(Duel duel, String message) {
        duel.first.sendMessage(message);
        duel.second.sendMessage(message);
    }

    // Nobody interferes with a duel, and duelists only hit each other
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        Player attacker = findAttacker(event.getDamager());
        if (attacker == null || attacker.equals(victim)) {
            return;
        }
        Duel duel = duels.get(victim.getUniqueId());
        if (duel != duels.get(attacker.getUniqueId()) || (duel != null && !duel.hasStarted())) {
            event.setCancelled(true);
        }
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

    // The deadly hit ends the duel instead of killing. Runs late, when the final damage is known.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDeadlyDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getFinalDamage() < player.getHealth()) {
            return;
        }
        Duel duel = duels.get(player.getUniqueId());
        if (duel != null) {
            event.setCancelled(true);
            win(duel, duel.opponentOf(player));
        }
    }

    // For example /kill, which is not damage that can be stopped
    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Duel duel = duels.get(event.getEntity().getUniqueId());
        if (duel != null) {
            win(duel, duel.opponentOf(event.getEntity()));
        }
    }

    // LOWEST, so that the duel is over before other plugins look at the quitting player
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        requests.keySet().removeIf(request -> request.from().equals(player.getUniqueId())
                || request.to().equals(player.getUniqueId()));
        Duel duel = duels.get(player.getUniqueId());
        if (duel != null) {
            win(duel, duel.opponentOf(player));
        }
    }

    private void win(Duel duel, Player winner) {
        finish(duel);
        Bukkit.broadcastMessage(ChatColor.GOLD + winner.getName() + " won the duel against "
                + duel.opponentOf(winner).getName() + "!");
    }

    // Everyone gets back the health from before the duel, so that a duel is no free healing
    private void finish(Duel duel) {
        duels.remove(duel.first.getUniqueId());
        duels.remove(duel.second.getUniqueId());
        restore(duel.first, duel.firstHealth);
        restore(duel.second, duel.secondHealth);
    }

    @SuppressWarnings("deprecation") // getMaxHealth is the only way that works in all versions
    private void restore(Player player, double health) {
        if (!player.isDead()) {
            player.setHealth(Math.min(health, player.getMaxHealth()));
            player.setFireTicks(0);
        }
    }
}
