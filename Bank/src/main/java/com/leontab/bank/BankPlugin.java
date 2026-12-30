package com.leontab.bank;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.UUID;

public class BankPlugin extends JavaPlugin {

    private DataFile data; // "<uuid>.amount" and "<uuid>.day": the day of the last interest

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "accounts.yml");
    }

    /** Returns the diamonds after some days. Parts of a diamond are lost, but everybody gets at least one. */
    static int grow(int amount, long days, double percent, int limit) {
        int result = amount;
        for (long day = 0; day < Math.min(days, 365) && result > 0 && percent > 0; day++) {
            result += Math.max(1, (int) (Math.min(result, limit) * percent / 100));
        }
        return result;
    }

    int updateAccount(UUID id, long today) {
        String path = id.toString();
        int amount = data.yaml.getInt(path + ".amount");
        long last = data.yaml.getLong(path + ".day", today);
        int now = grow(amount, today - last, getConfig().getDouble("interest", 2),
                Math.max(0, getConfig().getInt("interest-limit", 1000)));
        data.yaml.set(path + ".amount", now);
        data.yaml.set(path + ".day", today);
        return now;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have an account.");
            return true;
        }
        int saved = updateAccount(player.getUniqueId(), LocalDate.now().toEpochDay());
        if (args.length == 0) {
            data.save();
            player.sendMessage(ChatColor.AQUA + "You have " + saved + " diamonds in the bank.");
            return true;
        }
        boolean deposit = args[0].equalsIgnoreCase("deposit");
        if (args.length != 2 || !deposit && !args[0].equalsIgnoreCase("withdraw")
                || !args[1].matches("[1-9][0-9]{0,6}|all")) {
            return false;
        }
        int available = deposit ? Diamonds.count(player) : saved;
        int amount = args[1].equals("all") ? available : Integer.parseInt(args[1]);
        if (amount > available || amount == 0) {
            player.sendMessage(ChatColor.RED + "You only have " + available + " diamonds " + (deposit ? "with you."
                    : "in the bank."));
            return true;
        }
        int now = deposit ? saved + amount : saved - amount;
        data.yaml.set(player.getUniqueId() + ".amount", now);
        // Saved before the diamonds change, so that a crash never doubles them
        data.save();
        if (deposit) {
            Diamonds.take(player, amount);
        } else {
            Diamonds.give(player, amount);
        }
        player.sendMessage(ChatColor.GREEN + "Done. You have " + now + " diamonds in the bank.");
        return true;
    }
}
