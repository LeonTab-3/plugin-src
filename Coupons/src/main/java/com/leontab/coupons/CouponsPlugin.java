package com.leontab.coupons;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CouponsPlugin extends JavaPlugin {

    private DataFile data; // "<code>.item", ".uses" and ".players"

    @Override
    public void onEnable() {
        data = new DataFile(this, "coupons.yml");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String code = args.length == 0 ? "" : args[command.getName().equals("redeem") ? 0 : Math.min(1,
                args.length - 1)]
                .toLowerCase(Locale.ROOT);
        if (command.getName().equals("redeem")) {
            if (args.length != 1) {
                return false;
            }
            redeem(sender, code);
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(ChatColor.GOLD + "Codes: " + data.yaml.getKeys(false).stream()
                    .map(name -> name + " (" + data.yaml.getInt(name + ".uses") + " left)")
                    .collect(Collectors.joining(", ")));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("delete")) {
            boolean exists = data.yaml.contains(code);
            data.yaml.set(code, null);
            data.save();
            sender.sendMessage(exists ? ChatColor.YELLOW + "The code is gone." : ChatColor.RED
                    + "There is no such code.");
            return true;
        }
        if (args.length != 3 || !args[0].equalsIgnoreCase("create") || !args[2].matches("[1-9][0-9]{0,6}")) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have an item in their hand.");
            return true;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the present in your hand.");
        } else if (!code.matches("[a-z0-9_-]{3,30}") || data.yaml.contains(code)) {
            player.sendMessage(ChatColor.RED + "Choose a new code with 3 to 30 letters or digits.");
        } else {
            data.yaml.set(code + ".item", item.clone());
            data.yaml.set(code + ".uses", Integer.parseInt(args[2]));
            data.save();
            player.sendMessage(ChatColor.GREEN + "Players get it with /redeem " + code);
        }
        return true;
    }

    private void redeem(CommandSender sender, String code) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use a code.");
            return;
        }
        List<String> players = data.yaml.getStringList(code + ".players");
        String id = player.getUniqueId().toString();
        int uses = data.yaml.getInt(code + ".uses");
        ItemStack item = code.matches("[a-z0-9_-]{3,30}") ? data.yaml.getItemStack(code + ".item") : null;
        if (item == null || uses <= 0) {
            player.sendMessage(ChatColor.RED + "This code does not work.");
        } else if (players.contains(id)) {
            player.sendMessage(ChatColor.RED + "You already used this code.");
        } else {
            players.add(id);
            data.yaml.set(code + ".players", players);
            data.yaml.set(code + ".uses", uses - 1);
            data.save();
            Items.give(player, item);
            player.sendMessage(ChatColor.GREEN + "Here is your present!");
        }
    }
}
