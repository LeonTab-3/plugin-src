package com.leontab.snowfight;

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
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SnowFightPlugin extends JavaPlugin implements Listener {

    private static final int SNOWBALLS_PER_HIT = 2;
    private static final int SHOWN = 3;

    private int seconds;
    private int snowballs;
    private double push;
    private ItemStack reward;
    private final Map<UUID, Integer> points = new HashMap<>();
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task; // null = no fight

    @Override
    public void onEnable() {
        saveDefaultConfig();
        seconds = Math.max(10, getConfig().getInt("seconds", 180));
        snowballs = Math.max(0, Math.min(256, getConfig().getInt("snowballs", 16)));
        push = Math.max(0, Math.min(3, getConfig().getDouble("push", 0.6)));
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

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean start = args.length == 1 && args[0].equalsIgnoreCase("start");
        if (!start && (args.length != 1 || !args[0].equalsIgnoreCase("stop"))) {
            return false;
        }
        if (start == (task != null)) {
            sender.sendMessage(ChatColor.RED + (start ? "There already is a snowball fight."
                    : "There is no snowball fight."));
        } else if (start) {
            start();
        } else {
            stop();
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The snowball fight was stopped.");
        }
        return true;
    }

    private void start() {
        secondsLeft = seconds;
        bar = Bukkit.createBossBar("", BarColor.WHITE, BarStyle.SOLID);
        for (Player player : Bukkit.getOnlinePlayers()) {
            bar.addPlayer(player);
            give(player, new ItemStack(Material.SNOWBALL), snowballs);
        }
        updateBar();
        Bukkit.broadcastMessage(ChatColor.AQUA + "Snowball fight! Every hit is a point. You have " + seconds
                + " seconds.");
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    private static void give(Player player, ItemStack item, int amount) {
        while (amount > 0) {
            ItemStack stack = item.clone();
            stack.setAmount(Math.min(amount, item.getMaxStackSize()));
            amount -= stack.getAmount();
            // Dead players lose what is in their inventory
            for (ItemStack rest : player.isDead() ? List.of(stack)
                    : player.getInventory().addItem(stack).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    private void updateBar() {
        bar.setTitle("Snowball fight: " + secondsLeft + "s");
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
        List<Map.Entry<UUID, Integer>> best = points.entrySet().stream()
                .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed()).limit(SHOWN).toList();
        stop();
        Bukkit.broadcastMessage(ChatColor.AQUA + "The snowball fight is over!");
        if (best.isEmpty()) {
            Bukkit.broadcastMessage(ChatColor.GRAY + "Nobody hit anybody.");
            return;
        }
        for (int i = 0; i < best.size(); i++) {
            Bukkit.broadcastMessage(ChatColor.WHITE + "" + (i + 1) + ". "
                    + Bukkit.getOfflinePlayer(best.get(i).getKey()).getName() + ": " + best.get(i).getValue());
        }
        // With the same number of points everybody wins
        for (Map.Entry<UUID, Integer> entry : best) {
            Player winner = Bukkit.getPlayer(entry.getKey());
            if (winner != null && entry.getValue().equals(best.get(0).getValue())) {
                give(winner, reward, reward.getAmount());
            }
        }
    }

    private void stop() {
        if (task != null) {
            task.cancel();
            task = null;
            bar.removeAll();
            points.clear();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        if (task == null || !(event.getEntity() instanceof Snowball ball)
                || !(ball.getShooter() instanceof Player thrower) || !(event.getHitEntity() instanceof Player victim)
                || thrower.equals(victim)) {
            return;
        }
        int now = points.merge(thrower.getUniqueId(), 1, Integer::sum);
        give(thrower, new ItemStack(Material.SNOWBALL), SNOWBALLS_PER_HIT);
        thrower.playSound(thrower.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.5f);
        thrower.sendMessage(ChatColor.AQUA + "You hit " + victim.getName() + "! Points: " + now);
        Vector direction = ball.getVelocity().setY(0);
        if (push > 0 && direction.lengthSquared() > 0.0001) {
            victim.setVelocity(direction.normalize().multiply(push).setY(0.3));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (task != null) {
            bar.addPlayer(event.getPlayer());
        }
    }
}
