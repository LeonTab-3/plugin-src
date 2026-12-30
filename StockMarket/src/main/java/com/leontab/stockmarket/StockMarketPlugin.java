package com.leontab.stockmarket;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class StockMarketPlugin extends JavaPlugin {

    private DataFile data; // "prices.<company>" and "shares.<uuid>.<company>"

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "market.yml");
        for (String company : companies()) {
            if (!data.yaml.contains("prices." + company)) {
                data.yaml.set("prices." + company, (double) usualPrice(company));
            }
        }
        long ticks = Math.max(1, getConfig().getLong("minutes", 10)) * 1200;
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (String company : companies()) {
                double now = data.yaml.getDouble("prices." + company);
                data.yaml.set("prices." + company,
                        next(now, usualPrice(company), ThreadLocalRandom.current().nextGaussian()));
            }
            data.save();
        }, ticks, ticks);
    }

    private Set<String> companies() {
        ConfigurationSection section = getConfig().getConfigurationSection("companies");
        return section == null ? Set.of() : section.getKeys(false);
    }

    private int usualPrice(String company) {
        return Math.max(2, getConfig().getInt("companies." + company, 10));
    }

    /** Moves a price by chance. The further it is from the usual price, the more it is pulled back. */
    static double next(double now, int usual, double chance) {
        double pulled = now + (usual - now) * 0.03;
        return Math.max(usual * 0.2, Math.min(usual * 5, pulled * (1 + chance * 0.08)));
    }

    /** The bank keeps the rounding, so nobody can win by buying and selling at once. */
    int price(String company, boolean buying) {
        double price = data.yaml.getDouble("prices." + company);
        return (int) (buying ? Math.ceil(price * 1.02) : Math.max(1, Math.floor(price * 0.98)));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can trade.");
            return true;
        }
        if (args.length == 0) {
            player.sendMessage(ChatColor.GOLD + "Shares (you buy for / you sell for):");
            for (String company : companies()) {
                player.sendMessage(ChatColor.YELLOW + company + ": " + ChatColor.WHITE + price(company, true) + " / "
                        + price(company, false) + ChatColor.GRAY + "  you have " + shares(player, company));
            }
            return true;
        }
        boolean buying = args[0].equalsIgnoreCase("buy");
        if (args.length != 3 || !buying && !args[0].equalsIgnoreCase("sell") || !args[2].matches("[1-9][0-9]{0,3}")) {
            return false;
        }
        String company = companies().stream().filter(args[1]::equalsIgnoreCase).findFirst().orElse(null);
        int amount = Integer.parseInt(args[2]);
        if (company == null) {
            player.sendMessage(ChatColor.RED + "This company does not exist. See all with /stocks.");
            return true;
        }
        int diamonds = price(company, buying) * amount;
        int owned = shares(player, company);
        if (!buying && owned < amount) {
            player.sendMessage(ChatColor.RED + "You only have " + owned + " shares.");
        } else if (!buying || Diamonds.take(player, diamonds)) {
            int now = buying ? owned + amount : owned - amount;
            data.yaml.set("shares." + player.getUniqueId() + "." + company, now == 0 ? null : now);
            data.save();
            if (!buying) {
                Diamonds.give(player, diamonds);
            }
            player.sendMessage(ChatColor.GREEN + (buying ? "Bought " : "Sold ") + amount + " shares of " + company
                    + " for " + diamonds + " diamonds.");
        }
        return true;
    }

    private int shares(Player player, String company) {
        return data.yaml.getInt("shares." + player.getUniqueId() + "." + company);
    }
}
