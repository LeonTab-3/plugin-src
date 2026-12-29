package com.leontab.infection;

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

/** Zombies infect humans with a hit. The humans win if one of them is left when the time is up. */
public class InfectionPlugin extends JavaPlugin implements Listener {

    private static final int MIN_PLAYERS = 3;

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private final List<Player> humans = new ArrayList<>();
    private final List<Player> zombies = new ArrayList<>();
    private int roundSeconds;
    private ItemStack reward;
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task; // null = no game

    @Override
    public void onEnable() {
        saveDefaultConfig();
        roundSeconds = Math.max(10, getConfig().getInt("round-seconds", 300));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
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
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 3.");
        return new ItemStack(Material.DIAMOND, 3);
    }

    boolean isRunning() {
        return task != null;
    }

    List<Player> getHumans() {
        return humans;
    }

    List<Player> getZombies() {
        return zombies;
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
        if (!sender.hasPermission("infection.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == isRunning()) {
            sender.sendMessage(ChatColor.RED + (start ? "The game is already running." : "There is no game."));
        } else if (!start) {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            endGame();
        } else if (joined.size() < MIN_PLAYERS) {
            sender.sendMessage(ChatColor.RED + "At least " + MIN_PLAYERS + " players have to join with /infection.");
        } else {
            start();
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (isRunning()) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined Infection (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /infection!");
        }
    }

    private void start() {
        humans.addAll(joined);
        joined.clear();
        secondsLeft = roundSeconds;
        bar = Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SOLID);
        humans.forEach(bar::addPlayer);
        broadcast(ChatColor.GREEN + "Run! Hits by a zombie turn you into a zombie.");
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
        infect(humans.get(random.nextInt(humans.size())));
        updateGame();
    }

    private void infect(Player player) {
        humans.remove(player);
        zombies.add(player);
        broadcast(ChatColor.DARK_GREEN + player.getName() + " is a zombie now!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ZOMBIE_INFECT, 1, 1);
    }

    private void updateGame() {
        bar.setTitle(humans.size() + (humans.size() == 1 ? " human" : " humans") + " left, " + secondsLeft + "s");
        bar.setProgress((double) secondsLeft / roundSeconds);
        // Only a short effect, so it goes away by itself even after a crash
        for (Player zombie : zombies) {
            zombie.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 40, 0, false, false));
            zombie.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false));
        }
    }

    private void countDown() {
        secondsLeft--;
        if (secondsLeft > 0) {
            updateGame();
        } else {
            win("The humans", humans);
        }
    }

    private void win(String who, List<Player> winners) {
        Bukkit.broadcastMessage(ChatColor.GREEN + who + " won Infection!");
        List<Player> rewarded = List.copyOf(winners);
        endGame();
        for (Player winner : rewarded) {
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void endGame() {
        joined.clear();
        humans.clear();
        zombies.clear();
        if (isRunning()) {
            task.cancel();
            task = null;
            bar.removeAll();
        }
    }

    private void broadcast(String message) {
        humans.forEach(player -> player.sendMessage(message));
        zombies.forEach(player -> player.sendMessage(message));
    }

    private boolean isPlaying(Player player) {
        return humans.contains(player) || zombies.contains(player);
    }

    // Hits between players in the game do no damage
    @EventHandler(priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!isRunning() || !(event.getDamager() instanceof Player attacker)
                || !(event.getEntity() instanceof Player victim) || !isPlaying(attacker) || !isPlaying(victim)) {
            return;
        }
        event.setCancelled(true);
        if (zombies.contains(attacker) && humans.contains(victim)) {
            infect(victim);
            checkEnd();
        }
    }

    private void checkEnd() {
        if (humans.isEmpty()) {
            win("The zombies", zombies);
        } else if (zombies.isEmpty()) {
            // The last zombie left, so somebody else has to be one
            if (humans.size() == 1) {
                win(humans.get(0).getName(), humans);
                return;
            }
            infect(humans.get(random.nextInt(humans.size())));
            updateGame();
        } else {
            updateGame();
        }
    }

    // Dying is no way out either
    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (isRunning() && humans.contains(event.getEntity())) {
            infect(event.getEntity());
            checkEnd();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        if (isRunning() && isPlaying(player)) {
            humans.remove(player);
            zombies.remove(player);
            bar.removePlayer(player);
            broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
            checkEnd();
        }
    }
}
