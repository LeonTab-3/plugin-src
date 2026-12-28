package com.leontab.xpbank;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class XpBankPlugin extends JavaPlugin {

    // Above this, the formulas would not fit into an int any more
    private static final int MAX_LEVEL = 10_000;
    private static final int MAX_BANK = 1_000_000_000;

    private NamespacedKey bankKey;

    @Override
    public void onEnable() {
        bankKey = new NamespacedKey(this, "points");
    }

    int bankOf(Player player) {
        return player.getPersistentDataContainer().getOrDefault(bankKey, PersistentDataType.INTEGER, 0);
    }

    private void setBank(Player player, int points) {
        player.getPersistentDataContainer().set(bankKey, PersistentDataType.INTEGER, points);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have experience.");
            return true;
        }
        if (args.length == 0) {
            showBank(player);
            return true;
        }
        boolean deposit = args[0].equalsIgnoreCase("deposit");
        if (args.length != 2 || !deposit && !args[0].equalsIgnoreCase("withdraw")) {
            return false;
        }
        int levels;
        try {
            levels = args[1].equalsIgnoreCase("all") ? MAX_LEVEL : Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            levels = 0;
        }
        if (levels < 1 || levels > MAX_LEVEL) {
            player.sendMessage(ChatColor.RED + args[1] + " is not a valid number of levels.");
            return true;
        }
        int owned = Experience.pointsOf(player);
        int bank = bankOf(player);
        // Asking for too many levels simply moves everything
        int moved;
        if (deposit) {
            int target = levels >= player.getLevel() ? 0 : Experience.pointsAt(player.getLevel() - levels);
            // The progress towards the next level stays with the player, unless everything goes
            moved = target == 0 ? owned : Experience.pointsAt(player.getLevel()) - target;
            moved = Math.min(moved, MAX_BANK - bank);
        } else {
            int wanted = player.getLevel() + levels > MAX_LEVEL ? Integer.MAX_VALUE
                    : Experience.pointsAt(player.getLevel() + levels) - owned;
            moved = -Math.min(wanted, bank);
        }
        if (moved == 0) {
            player.sendMessage(ChatColor.RED + (deposit ? "You have no experience, or your bank is full." : "Your bank is empty."));
            return true;
        }
        setBank(player, bank + moved);
        Experience.setPoints(player, owned - moved);
        showBank(player);
        return true;
    }

    private void showBank(Player player) {
        int points = bankOf(player);
        int level = 0;
        while (Experience.pointsAt(level + 1) <= points) {
            level++;
        }
        player.sendMessage(ChatColor.GREEN + "In your bank: " + points + " points, enough for level " + level + ".");
    }
}
