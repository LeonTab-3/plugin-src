package com.leontab.hotpotato;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Whoever holds the potato when it explodes is out. The last player wins. */
public class HotPotatoPlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();
    // Before the game: who has joined. During the game: who is still in.
    private final List<Player> players = new ArrayList<>();
    private int fuseSeconds;
    private ItemStack reward;
    private Player holder; // null = no game
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        fuseSeconds = Math.max(5, getConfig().getInt("fuse-seconds", 30));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        endGame();
    }

    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 5.");
        return new ItemStack(Material.DIAMOND, 5);
    }

    Player getHolder() {
        return holder;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                joinOrLeave(player);
            } else {
                sender.sendMessage("Only players can join.");
            }
            return true;
        }
        boolean start = args[0].equalsIgnoreCase("start");
        if (args.length != 1 || !start && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        if (!sender.hasPermission("hotpotato.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start) {
            start(sender);
        } else if (holder == null) {
            sender.sendMessage(ChatColor.RED + "There is no game.");
        } else {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            endGame();
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (holder != null) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (players.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            players.add(player);
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " joined Hot Potato (" + players.size()
                    + (players.size() == 1 ? " player" : " players") + "). Join with /hotpotato!");
        }
    }

    private void start(CommandSender sender) {
        if (holder != null) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
            return;
        }
        if (players.size() < 2) {
            sender.sendMessage(ChatColor.RED + "At least 2 players have to join with /hotpotato.");
            return;
        }
        bar = Bukkit.createBossBar("", BarColor.RED, BarStyle.SOLID);
        players.forEach(bar::addPlayer);
        broadcast(ChatColor.GOLD + "Hit another player to pass on the potato!");
        newPotato();
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    private void newPotato() {
        secondsLeft = fuseSeconds;
        give(players.get(random.nextInt(players.size())));
    }

    private void give(Player player) {
        if (holder != null) {
            holder.removePotionEffect(PotionEffectType.GLOWING);
        }
        holder = player;
        broadcast(ChatColor.RED + player.getName() + " has the hot potato!");
        updateHolder();
    }

    private void updateHolder() {
        bar.setTitle(holder.getName() + " has the potato: " + secondsLeft + "s");
        bar.setProgress((double) secondsLeft / fuseSeconds);
        // Only a short effect, so it goes away by itself even after a crash
        holder.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 40, 0, false, false));
    }

    private void countDown() {
        secondsLeft--;
        if (secondsLeft > 0) {
            updateHolder();
            return;
        }
        holder.getWorld().playSound(holder.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
        removePlayer(holder, "The potato exploded! " + holder.getName() + " is out.");
    }

    private void removePlayer(Player player, String reason) {
        broadcast(ChatColor.RED + reason);
        players.remove(player);
        bar.removePlayer(player);
        player.removePotionEffect(PotionEffectType.GLOWING);
        if (players.size() == 1) {
            Player winner = players.get(0);
            Bukkit.broadcastMessage(ChatColor.GOLD + winner.getName() + " won Hot Potato!");
            endGame();
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        } else if (player.equals(holder)) {
            newPotato();
        }
    }

    private void endGame() {
        players.clear();
        if (holder != null) {
            holder.removePotionEffect(PotionEffectType.GLOWING);
            holder = null;
            bar.removeAll();
            task.cancel();
        }
    }

    private void broadcast(String message) {
        players.forEach(player -> player.sendMessage(message));
    }

    // Hits between players in the game do no damage. A hit by the holder passes on the potato.
    @EventHandler(priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent event) {
        if (holder == null || !(event.getDamager() instanceof Player attacker)
                || !(event.getEntity() instanceof Player victim)
                || !players.contains(attacker) || !players.contains(victim)) {
            return;
        }
        event.setCancelled(true);
        if (attacker.equals(holder) && !victim.equals(holder)) {
            give(victim);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (holder != null && players.contains(event.getEntity())) {
            removePlayer(event.getEntity(), event.getEntity().getName() + " died and is out.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (holder == null) {
            players.remove(event.getPlayer());
        } else if (players.contains(event.getPlayer())) {
            removePlayer(event.getPlayer(), event.getPlayer().getName() + " left and is out.");
        }
    }
}
