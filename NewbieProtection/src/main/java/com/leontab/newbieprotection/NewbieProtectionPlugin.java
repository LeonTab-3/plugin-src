package com.leontab.newbieprotection;

import org.bukkit.Bukkit;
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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class NewbieProtectionPlugin extends JavaPlugin implements Listener {

    // The seconds that are left, stored on the player. Players without it are not protected.
    private NamespacedKey secondsKey;
    private int minutes;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        secondsKey = new NamespacedKey(this, "seconds");
        minutes = Math.max(0, getConfig().getInt("minutes", 30));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    int secondsLeft(Player player) {
        return player.getPersistentDataContainer().getOrDefault(secondsKey, PersistentDataType.INTEGER, 0);
    }

    void protect(Player player, int seconds) {
        if (seconds > 0) {
            player.getPersistentDataContainer().set(secondsKey, PersistentDataType.INTEGER, seconds);
        } else {
            player.getPersistentDataContainer().remove(secondsKey);
        }
    }

    private void countDown() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            int left = secondsLeft(player);
            if (left > 0) {
                protect(player, left - 1);
                if (left == 1) {
                    player.sendMessage(ChatColor.RED + "Your protection is over. Other players can attack you now.");
                }
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!event.getPlayer().hasPlayedBefore() && minutes > 0) {
            startProtection(event.getPlayer());
        }
    }

    void startProtection(Player player) {
        protect(player, minutes * 60);
        player.sendMessage(ChatColor.GREEN + "Welcome! Other players cannot hurt you for " + minutes
                + " minutes. You cannot hurt them either. End it with /protection end.");
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Player attacker = playerBehind(event.getDamager());
        if (attacker == null || !(event.getEntity() instanceof Player victim) || attacker.equals(victim)) {
            return;
        }
        if (secondsLeft(victim) > 0) {
            event.setCancelled(true);
            attacker.sendMessage(ChatColor.RED + victim.getName() + " is new here and still protected.");
        } else if (secondsLeft(attacker) > 0) {
            event.setCancelled(true);
            attacker.sendMessage(ChatColor.RED + "You are protected, so you cannot fight. Use /protection end first.");
        }
    }

    private static Player playerBehind(Entity attacker) {
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        if (attacker instanceof TNTPrimed tnt && tnt.getSource() instanceof Player source) {
            return source;
        }
        if (attacker instanceof AreaEffectCloud cloud && cloud.getSource() instanceof Player source) {
            return source;
        }
        return attacker instanceof Player player ? player : null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can be protected.");
            return true;
        }
        int left = secondsLeft(player);
        if (left == 0) {
            player.sendMessage(ChatColor.YELLOW + "You are not protected.");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(ChatColor.GREEN + "You are protected for " + (left + 59) / 60 + " more minutes.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("end")) {
            protect(player, 0);
            player.sendMessage(ChatColor.RED + "Your protection is over. Other players can attack you now.");
            return true;
        }
        return false;
    }
}
