package com.leontab.loans;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class LoansPlugin extends JavaPlugin {

    private DataFile data; // "<uuid>.debt" and "<uuid>.until"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "loans.yml");
        getServer().getScheduler().runTaskTimer(this, () -> collect(System.currentTimeMillis()), 1200, 1200);
    }

    private int debt(Player player) {
        return data.yaml.getInt(player.getUniqueId() + ".debt");
    }

    private void pay(Player player, int amount) {
        int left = debt(player) - amount;
        if (left > 0) {
            data.yaml.set(player.getUniqueId() + ".debt", left);
        } else {
            data.yaml.set(player.getUniqueId().toString(), null);
        }
        data.save();
        player.sendMessage(ChatColor.GREEN + "You paid " + amount + " diamonds back. "
                + (left > 0 ? left + " are left." : "Your loan is gone."));
    }

    /** Takes diamonds from everybody whose time is over. */
    void collect(long now) {
        for (Player player : getServer().getOnlinePlayers()) {
            int amount = Math.min(debt(player), Diamonds.count(player));
            if (amount > 0 && data.yaml.getLong(player.getUniqueId() + ".until") <= now) {
                Diamonds.take(player, amount);
                player.sendMessage(ChatColor.RED + "The time for your loan is over.");
                pay(player, amount);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can borrow diamonds.");
            return true;
        }
        int debt = debt(player);
        if (args.length == 0) {
            long hours = (data.yaml.getLong(player.getUniqueId() + ".until") - System.currentTimeMillis()) / 3_600_000;
            player.sendMessage(debt == 0 ? ChatColor.YELLOW + "You have no loan. Take one with /loan <diamonds>."
                    : ChatColor.YELLOW + "You owe " + debt + " diamonds. " + Math.max(0, hours) + " hours are left.");
        } else if (args[0].equalsIgnoreCase("pay") && args.length <= 2
                && (args.length == 1 || args[1].matches("[1-9][0-9]{0,5}"))) {
            int amount = Math.min(debt, args.length == 1 ? debt : Integer.parseInt(args[1]));
            if (debt == 0) {
                player.sendMessage(ChatColor.YELLOW + "You have no loan.");
            } else if (Diamonds.take(player, amount)) {
                pay(player, amount);
            }
        } else if (args.length == 1 && args[0].matches("[1-9][0-9]{0,5}")) {
            borrow(player, Integer.parseInt(args[0]));
        } else {
            return false;
        }
        return true;
    }

    private void borrow(Player player, int amount) {
        int most = Math.max(1, getConfig().getInt("max-diamonds", 32));
        if (debt(player) > 0) {
            player.sendMessage(ChatColor.RED + "First pay your old loan back.");
        } else if (amount > most) {
            player.sendMessage(ChatColor.RED + "You can borrow up to " + most + " diamonds.");
        } else {
            double percent = Math.max(0, getConfig().getDouble("interest", 20));
            int days = Math.max(1, getConfig().getInt("days", 3));
            int debt = (int) Math.ceil(amount * (100 + percent) / 100);
            data.yaml.set(player.getUniqueId() + ".debt", debt);
            data.yaml.set(player.getUniqueId() + ".until", System.currentTimeMillis() + days * 86_400_000L);
            data.save();
            Diamonds.give(player, amount);
            player.sendMessage(ChatColor.GREEN + "Here are " + amount + " diamonds. Pay " + debt + " back within "
                    + days + " days.");
        }
    }
}
