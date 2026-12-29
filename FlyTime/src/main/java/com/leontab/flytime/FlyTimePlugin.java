package com.leontab.flytime;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class FlyTimePlugin extends JavaPlugin implements Listener {

    private static final int MAX_ITEMS = 1000;

    // The seconds that are left, stored on the player
    private NamespacedKey secondsKey;
    private Material currency;
    private int secondsPerItem;
    // Who can fly because of this plugin. Creative mode has nothing to do with it.
    private final Set<UUID> flying = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        secondsKey = new NamespacedKey(this, "seconds");
        secondsPerItem = Math.max(1, Math.min(1440, getConfig().getInt("minutes-per-item", 2))) * 60;
        String name = getConfig().getString("currency", "DIAMOND");
        currency = Material.matchMaterial(name);
        if (currency == null || !currency.isItem() || currency.isAir()) {
            getLogger().warning("Unknown currency " + name + " in the config.yml, using DIAMOND.");
            currency = Material.DIAMOND;
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    @Override
    public void onDisable() {
        for (Player player : List.copyOf(Bukkit.getOnlinePlayers())) {
            stopFlying(player);
        }
    }

    int secondsLeft(Player player) {
        return player.getPersistentDataContainer().getOrDefault(secondsKey, PersistentDataType.INTEGER, 0);
    }

    private void setSeconds(Player player, int seconds) {
        player.getPersistentDataContainer().set(secondsKey, PersistentDataType.INTEGER, seconds);
    }

    // Time only passes while flying is turned on
    private void countDown() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!flying.contains(player.getUniqueId())) {
                continue;
            }
            // In creative mode flying is free
            if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                continue;
            }
            // The server ends the flight when the game mode changes. The time must not go on without it.
            if (!player.getAllowFlight()) {
                flying.remove(player.getUniqueId());
                player.sendMessage(ChatColor.YELLOW + "Flying is off. You have " + format(secondsLeft(player))
                        + " left.");
                continue;
            }
            int left = secondsLeft(player) - 1;
            setSeconds(player, Math.max(0, left));
            if (left <= 0) {
                stopFlying(player);
                player.sendMessage(ChatColor.RED + "Your flying time is over. Buy more with /fly buy.");
            } else if (left == 30) {
                player.sendMessage(ChatColor.YELLOW + "You can fly for 30 more seconds.");
            }
        }
    }

    private void stopFlying(Player player) {
        if (!flying.remove(player.getUniqueId())) {
            return;
        }
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        boolean inTheAir = player.isFlying();
        player.setAllowFlight(false);
        if (inTheAir) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 20 * 20, 0));
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can fly.");
            return true;
        }
        if (args.length == 0) {
            toggle(player);
            return true;
        }
        if (args.length != 2 || !args[0].equalsIgnoreCase("buy")) {
            return false;
        }
        int amount;
        try {
            amount = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            amount = 0;
        }
        buy(player, amount);
        return true;
    }

    private void toggle(Player player) {
        if (flying.contains(player.getUniqueId())) {
            stopFlying(player);
            player.sendMessage(ChatColor.YELLOW + "Flying is off. You have " + format(secondsLeft(player)) + " left.");
        } else if (player.getAllowFlight()) {
            player.sendMessage(ChatColor.RED + "You can already fly.");
        } else if (secondsLeft(player) == 0) {
            player.sendMessage(ChatColor.RED + "You have no flying time. One " + currencyName() + " buys "
                    + secondsPerItem / 60 + " minutes: /fly buy <amount>");
        } else {
            flying.add(player.getUniqueId());
            player.setAllowFlight(true);
            player.sendMessage(ChatColor.GREEN + "Jump twice to fly. You have " + format(secondsLeft(player)) + ".");
        }
    }

    private void buy(Player player, int amount) {
        if (amount < 1 || amount > MAX_ITEMS) {
            player.sendMessage(ChatColor.RED + "The amount must be a number between 1 and " + MAX_ITEMS + ".");
            return;
        }
        if (!player.getInventory().containsAtLeast(new ItemStack(currency), amount)) {
            player.sendMessage(ChatColor.RED + "You do not have " + amount + "x " + currencyName() + ".");
            return;
        }
        long total = secondsLeft(player) + (long) amount * secondsPerItem;
        if (total > Integer.MAX_VALUE) {
            player.sendMessage(ChatColor.RED + "You already have more than enough.");
            return;
        }
        player.getInventory().removeItem(new ItemStack(currency, amount));
        setSeconds(player, (int) total);
        player.sendMessage(ChatColor.GREEN + "You can now fly for " + format((int) total) + ". Start with /fly.");
    }

    private String currencyName() {
        return currency.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static String format(int seconds) {
        return seconds / 60 + "m " + seconds % 60 + "s";
    }

    // Flying would be unfair in a fight
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFight(EntityDamageByEntityEvent event) {
        Entity attacker = event.getDamager();
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            attacker = shooter;
        }
        if (attacker instanceof Player player && event.getEntity() instanceof Player victim) {
            endBecauseOfFight(player);
            endBecauseOfFight(victim);
        }
    }

    private void endBecauseOfFight(Player player) {
        if (flying.contains(player.getUniqueId())) {
            stopFlying(player);
            player.sendMessage(ChatColor.RED + "You cannot fly during a fight.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stopFlying(event.getPlayer());
    }
}
