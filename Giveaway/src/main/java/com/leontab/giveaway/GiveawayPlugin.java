package com.leontab.giveaway;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class GiveawayPlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private int seconds;
    private Player giver;
    private ItemStack prize; // null = no giveaway
    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        seconds = Math.max(5, getConfig().getInt("seconds", 60));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        if (prize != null) {
            giveBack();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "start" -> start(player);
            case "join" -> join(player);
            default -> {
                return false;
            }
        }
        return true;
    }

    private void start(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (prize != null) {
            player.sendMessage(ChatColor.RED + "Wait until the current giveaway is over.");
        } else if (item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the item that you want to give away.");
        } else {
            prize = item.clone();
            giver = player;
            player.getInventory().setItemInMainHand(null);
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " gives away " + describe(prize)
                    + "! Join within " + seconds + " seconds with /giveaway join");
            task = getServer().getScheduler().runTaskLater(this, () -> finish(), seconds * 20L);
        }
    }

    private static String describe(ItemStack item) {
        String name = item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        // The real item stands next to its own name, so nobody can sell dirt as a diamond
        return item.getAmount() + "x " + name + (item.getItemMeta().hasDisplayName()
                ? " (" + item.getItemMeta().getDisplayName() + ChatColor.GOLD + ")" : "");
    }

    private void join(Player player) {
        if (prize == null) {
            player.sendMessage(ChatColor.RED + "There is no giveaway.");
        } else if (player.equals(giver)) {
            player.sendMessage(ChatColor.RED + "This is your own giveaway.");
        } else if (joined.contains(player)) {
            player.sendMessage(ChatColor.RED + "You already joined.");
        } else {
            joined.add(player);
            player.sendMessage(ChatColor.GREEN + "You joined. Good luck!");
        }
    }

    private void finish() {
        if (joined.isEmpty()) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "Nobody joined the giveaway.");
            giveBack();
            return;
        }
        Player winner = joined.get(random.nextInt(joined.size()));
        Bukkit.broadcastMessage(ChatColor.GOLD + winner.getName() + " won " + describe(prize) + "!");
        give(winner);
    }

    private void giveBack() {
        give(giver);
    }

    private void give(Player player) {
        if (player.isDead()) {
            // Dead players lose what is in their inventory
            player.getWorld().dropItemNaturally(player.getLocation(), prize);
        } else {
            for (ItemStack rest : player.getInventory().addItem(prize).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
        prize = null;
        giver = null;
        joined.clear();
        task.cancel();
    }

    // First, because the server saves the items of a player right after this event
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        joined.remove(event.getPlayer());
        if (prize != null && event.getPlayer().equals(giver)) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The giveaway is over, because " + giver.getName() + " left.");
            giveBack();
        }
    }
}
