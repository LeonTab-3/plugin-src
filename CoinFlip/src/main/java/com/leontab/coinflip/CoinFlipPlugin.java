package com.leontab.coinflip;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class CoinFlipPlugin extends JavaPlugin implements Listener {

    // Twice this still fits into an inventory, even if the currency does not stack well
    private static final int HIGHEST_MAX_BET = 1000;

    // The items of an open bet are already taken from the player
    private final Map<UUID, Integer> bets = new LinkedHashMap<>();
    private Material currency;
    private int maxBet;
    // The tests replace it
    Random random = new Random();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxBet = Math.max(1, Math.min(HIGHEST_MAX_BET, getConfig().getInt("max-bet", 64)));
        String name = getConfig().getString("currency", "DIAMOND");
        currency = Material.matchMaterial(name);
        if (currency == null || !currency.isItem() || currency.isAir()) {
            getLogger().warning("Unknown currency " + name + " in the config.yml, using DIAMOND.");
            currency = Material.DIAMOND;
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        for (UUID id : List.copyOf(bets.keySet())) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                giveBack(player);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can bet.");
            return true;
        }
        if (args.length == 0) {
            list(player);
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("accept")) {
            accept(player, args[1]);
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("cancel")) {
            player.sendMessage(giveBack(player) ? ChatColor.YELLOW + "You got your bet back."
                    : ChatColor.RED + "You have no bet.");
            return true;
        }
        try {
            offer(player, Integer.parseInt(args[0]));
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private void list(Player player) {
        player.sendMessage(ChatColor.GOLD + (bets.isEmpty() ? "Nobody bets right now. Start with /coinflip <amount>."
                : "Open bets:"));
        bets.forEach((id, amount) -> {
            Player other = Bukkit.getPlayer(id);
            if (other != null && player.canSee(other)) {
                player.sendMessage(ChatColor.YELLOW + other.getName() + ": " + describe(amount));
            }
        });
    }

    private void offer(Player player, int amount) {
        if (amount < 1 || amount > maxBet) {
            player.sendMessage(ChatColor.RED + "You can bet between 1 and " + maxBet + ".");
        } else if (bets.containsKey(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You already have a bet. Take it back with /coinflip cancel.");
        } else if (take(player, amount)) {
            bets.put(player.getUniqueId(), amount);
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " bets " + describe(amount)
                    + ". Bet against them with /coinflip accept " + player.getName());
        }
    }

    private void accept(Player player, String name) {
        Player other = Bukkit.getPlayerExact(name);
        Integer amount = other == null ? null : bets.get(other.getUniqueId());
        if (amount == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + name + " has no bet.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot bet against yourself.");
        } else if (take(player, amount)) {
            bets.remove(other.getUniqueId());
            Player winner = random.nextBoolean() ? player : other;
            give(winner, amount * 2);
            Bukkit.broadcastMessage(ChatColor.GOLD + "The coin flips... " + winner.getName() + " wins "
                    + describe(amount * 2) + " against " + (winner.equals(player) ? other : player).getName() + "!");
        }
    }

    private boolean take(Player player, int amount) {
        if (!player.getInventory().containsAtLeast(new ItemStack(currency), amount)) {
            player.sendMessage(ChatColor.RED + "You do not have " + describe(amount) + ".");
            return false;
        }
        player.getInventory().removeItem(new ItemStack(currency, amount));
        return true;
    }

    private boolean giveBack(Player player) {
        Integer amount = bets.remove(player.getUniqueId());
        if (amount == null) {
            return false;
        }
        give(player, amount);
        return true;
    }

    private void give(Player player, int amount) {
        int left = amount;
        while (left > 0) {
            ItemStack stack = new ItemStack(currency, Math.min(left, currency.getMaxStackSize()));
            left -= stack.getAmount();
            if (player.isDead()) {
                // The inventory of a dead player is about to be emptied
                player.getWorld().dropItemNaturally(player.getLocation(), stack);
                continue;
            }
            for (ItemStack rest : player.getInventory().addItem(stack).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    private String describe(int amount) {
        return amount + "x " + currency.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    // LOWEST, so that the items are back before other plugins look at the quitting player
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        giveBack(event.getPlayer());
    }
}
