package com.leontab.lasertag;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class LaserTagPlugin extends JavaPlugin implements Listener {

    private static final double WIDTH = 0.2; // Makes it a bit easier to hit somebody

    private final List<Player> joined = new ArrayList<>();
    private final Map<Player, Integer> points = new LinkedHashMap<>(); // Everybody who plays
    private final Map<Player, Long> loadedAt = new HashMap<>(); // When they can shoot again
    private final Map<Player, Long> backAt = new HashMap<>(); // When they are in the game again after a hit
    private NamespacedKey key;
    private int seconds;
    private int range;
    private long cooldownMillis;
    private long pauseMillis;
    private ItemStack reward;
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task; // null = no game

    // The tests replace these
    Clock clock = Clock.systemUTC();
    Function<Player, RayTraceResult> aim = this::findTarget;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "gun");
        seconds = Math.max(10, getConfig().getInt("seconds", 180));
        range = Math.max(5, Math.min(100, getConfig().getInt("range", 50)));
        cooldownMillis = (long) (Math.max(0, getConfig().getDouble("cooldown", 0.5)) * 1000);
        pauseMillis = (long) (Math.max(0, getConfig().getDouble("pause", 3)) * 1000);
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        stop();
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

    private ItemStack createGun() {
        ItemStack gun = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = gun.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Laser");
        meta.setLore(List.of(ChatColor.GRAY + "Right-click to shoot"));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        gun.setItemMeta(meta);
        return gun;
    }

    boolean isGun(ItemStack item) {
        return item != null && item.getType() == Material.BLAZE_ROD
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    private void removeGuns(Player player) {
        ItemStack[] items = player.getInventory().getContents();
        for (int slot = 0; slot < items.length; slot++) {
            if (isGun(items[slot])) {
                player.getInventory().setItem(slot, null);
            }
        }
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
        if (!sender.hasPermission("lasertag.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == isRunning()) {
            sender.sendMessage(ChatColor.RED + (start ? "The game is already running." : "There is no game."));
        } else if (start) {
            start(sender);
        } else {
            broadcast(ChatColor.YELLOW + "The game was stopped.");
            stop();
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
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined Laser Tag (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /lasertag!");
        }
    }

    private void start(CommandSender sender) {
        for (Player player : List.copyOf(joined)) {
            if (player.isDead() || player.getInventory().firstEmpty() < 0) {
                joined.remove(player);
                player.sendMessage(ChatColor.RED + "You are not in the game, because you have no room for the laser.");
            }
        }
        if (joined.size() < 2) {
            sender.sendMessage(ChatColor.RED + "At least 2 players have to join with /lasertag.");
            return;
        }
        secondsLeft = seconds;
        bar = Bukkit.createBossBar("", BarColor.RED, BarStyle.SOLID);
        for (Player player : joined) {
            points.put(player, 0);
            player.getInventory().addItem(createGun());
            bar.addPlayer(player);
        }
        joined.clear();
        updateBar();
        broadcast(ChatColor.GREEN + "Laser Tag begins! Hold the laser and right-click to shoot. You have " + seconds
                + " seconds.");
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    private void broadcast(String message) {
        points.keySet().forEach(player -> player.sendMessage(message));
    }

    private void updateBar() {
        bar.setTitle("Laser Tag: " + secondsLeft + "s");
        bar.setProgress((double) secondsLeft / seconds);
    }

    private void countDown() {
        secondsLeft--;
        if (secondsLeft <= 0) {
            finish();
        } else {
            updateBar();
        }
    }

    private void finish() {
        Map<Player, Integer> result = new LinkedHashMap<>(points);
        stop();
        int best = Collections.max(result.values());
        if (best == 0) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "Laser Tag is over. Nobody hit anybody.");
            return;
        }
        // With the same number of points everybody wins
        List<Player> winners = result.keySet().stream().filter(player -> result.get(player) == best).toList();
        Bukkit.broadcastMessage(ChatColor.GREEN + String.join(", ", winners.stream().map(Player::getName).toList())
                + " won Laser Tag with " + best + (best == 1 ? " hit!" : " hits!"));
        for (Player winner : winners) {
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void stop() {
        joined.clear();
        if (!isRunning()) {
            return;
        }
        task.cancel();
        task = null;
        bar.removeAll();
        points.keySet().forEach(this::removeGuns);
        points.clear();
        loadedAt.clear();
        backAt.clear();
    }

    private boolean isOut(Player player) {
        return backAt.getOrDefault(player, 0L) > clock.millis();
    }

    private RayTraceResult findTarget(Player shooter) {
        return shooter.getWorld().rayTrace(shooter.getEyeLocation(), shooter.getEyeLocation().getDirection(), range,
                FluidCollisionMode.NEVER, true, WIDTH, entity -> entity instanceof Player player
                        && !player.equals(shooter) && points.containsKey(player) && !isOut(player));
    }

    // Without ignoreCancelled, because clicks into the air are always cancelled at first
    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!isGun(event.getItem()) || event.getAction() == Action.PHYSICAL) {
            return;
        }
        event.setCancelled(true);
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        long now = clock.millis();
        if (!points.containsKey(player) || loadedAt.getOrDefault(player, 0L) > now) {
            return;
        }
        if (isOut(player)) {
            player.sendMessage(ChatColor.RED + "You were hit and cannot shoot yet.");
            return;
        }
        loadedAt.put(player, now + cooldownMillis);
        shoot(player);
    }

    private void shoot(Player shooter) {
        RayTraceResult result = aim.apply(shooter);
        Location eye = shooter.getEyeLocation();
        double length = result == null ? range : result.getHitPosition().distance(eye.toVector());
        for (double distance = 1; distance < length; distance += 0.5) {
            Location point = eye.clone().add(eye.getDirection().multiply(distance));
            for (Player player : points.keySet()) {
                if (player.getWorld().equals(point.getWorld())) {
                    player.spawnParticle(Particle.CRIT, point, 0); // 0 = one that does not move
                }
            }
        }
        shooter.getWorld().playSound(eye, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 0.5f, 2);
        if (result == null || !(result.getHitEntity() instanceof Player victim) || !points.containsKey(victim)) {
            return;
        }
        backAt.put(victim, clock.millis() + pauseMillis);
        int now = points.merge(shooter, 1, Integer::sum);
        shooter.playSound(shooter.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        victim.playSound(victim.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 0.5f);
        shooter.sendMessage(ChatColor.GREEN + "You hit " + victim.getName() + "! Points: " + now);
        victim.sendMessage(ChatColor.RED + shooter.getName() + " hit you!");
    }

    // The laser stays with the player, so nobody can keep one in a chest
    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        boolean swapsGun = event.getClick() == ClickType.NUMBER_KEY
                && isGun(event.getWhoClicked().getInventory().getItem(event.getHotbarButton()))
                || event.getClick() == ClickType.SWAP_OFFHAND
                && isGun(event.getWhoClicked().getInventory().getItemInOffHand());
        if (swapsGun || isGun(event.getCurrentItem()) || isGun(event.getCursor())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (isGun(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    // Item frames and armor stands would take the laser
    @EventHandler(ignoreCancelled = true)
    public void onClickEntity(PlayerInteractEntityEvent event) {
        if (isGun(event.getPlayer().getInventory().getItem(event.getHand()))
                && !(event.getRightClicked() instanceof Player)) {
            event.setCancelled(true);
        }
    }

    // The click on an armor stand is an event of its own
    @EventHandler(ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        if (isGun(event.getPlayerItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isGun);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        removeGuns(player); // The game can be over, and with keepInventory it is still there
        if (points.containsKey(player)) {
            player.getInventory().addItem(createGun());
        }
    }

    // Only after a crash
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        removeGuns(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        if (!points.containsKey(player)) {
            return;
        }
        removeGuns(player);
        points.remove(player);
        loadedAt.remove(player);
        backAt.remove(player);
        bar.removePlayer(player);
        broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
        if (points.size() < 2) {
            finish();
        }
    }
}
