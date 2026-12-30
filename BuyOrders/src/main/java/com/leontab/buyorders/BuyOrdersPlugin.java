package com.leontab.buyorders;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class BuyOrdersPlugin extends JavaPlugin {

    private static final int MAX_AMOUNT = 2304; // A full double chest of stacks of 64 has 3456

    private DataFile data; // "next", "orders.<number>.owner|name|item|amount|price" and "ready.<uuid>": items

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "orders.yml");
    }

    private List<String> numbers() {
        ConfigurationSection section = data.yaml.getConfigurationSection("orders");
        return section == null ? List.of() : List.copyOf(section.getKeys(false));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can order.");
            return true;
        }
        if (args.length == 0) {
            show(player);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("collect") && args.length == 1) {
            collect(player);
            return true;
        }
        if (action.equals("create") && args.length == 4 && args[2].matches("[1-9][0-9]{0,3}")
                && args[3].matches("[1-9][0-9]{0,3}")) {
            create(player, Material.matchMaterial(args[1]), Integer.parseInt(args[2]), Integer.parseInt(args[3]));
            return true;
        }
        if (args.length != 2 || !action.equals("deliver") && !action.equals("cancel")) {
            return false;
        }
        if (!args[1].matches("[0-9]{1,9}") || !data.yaml.contains("orders." + args[1])) {
            player.sendMessage(ChatColor.RED + "There is no order with this number.");
        } else if (action.equals("cancel")) {
            cancel(player, "orders." + args[1]);
        } else {
            deliver(player, "orders." + args[1]);
        }
        return true;
    }

    private void show(Player player) {
        player.sendMessage(ChatColor.GOLD + (numbers().isEmpty() ? "There are no orders." : "Orders:"));
        for (String number : numbers()) {
            ConfigurationSection order = data.yaml.getConfigurationSection("orders." + number);
            player.sendMessage(ChatColor.YELLOW + "#" + number + " " + order.getString("name") + ": " + ChatColor.WHITE
                    + order.getInt("amount") + " " + order.getString("item").toLowerCase(Locale.ROOT) + " for "
                    + order.getInt("price") + " diamonds");
        }
        if (!data.yaml.getList("ready." + player.getUniqueId(), List.of()).isEmpty()) {
            player.sendMessage(ChatColor.GREEN + "Something was delivered for you: /order collect");
        }
    }

    private void create(Player player, Material item, int amount, int price) {
        String id = player.getUniqueId().toString();
        int limit = Math.max(1, getConfig().getInt("max-orders", 5));
        if (item == null || !item.isItem() || item.isAir()) {
            player.sendMessage(ChatColor.RED + "This item does not exist.");
        } else if (amount > MAX_AMOUNT) {
            player.sendMessage(ChatColor.RED + "You can order up to " + MAX_AMOUNT + " pieces.");
        } else if (numbers().stream().filter(n -> id.equals(data.yaml.getString("orders." + n + ".owner"))).count()
                >= limit) {
            player.sendMessage(ChatColor.RED + "You already have " + limit + " orders.");
        } else if (Diamonds.take(player, price)) {
            int number = data.yaml.getInt("next", 1);
            data.yaml.set("next", number + 1);
            String path = "orders." + number;
            data.yaml.set(path + ".owner", id);
            data.yaml.set(path + ".name", player.getName());
            data.yaml.set(path + ".item", item.name());
            data.yaml.set(path + ".amount", amount);
            data.yaml.set(path + ".price", price);
            data.save();
            player.sendMessage(ChatColor.GREEN + "Your order has the number " + number + ".");
        }
    }

    private void cancel(Player player, String path) {
        if (!player.getUniqueId().toString().equals(data.yaml.getString(path + ".owner"))) {
            player.sendMessage(ChatColor.RED + "This is not your order.");
            return;
        }
        int price = data.yaml.getInt(path + ".price");
        data.yaml.set(path, null);
        data.save();
        Diamonds.give(player, price);
        player.sendMessage(ChatColor.YELLOW + "The order is gone. You got your diamonds back.");
    }

    private void deliver(Player player, String path) {
        String owner = data.yaml.getString(path + ".owner");
        Material type = Material.valueOf(data.yaml.getString(path + ".item"));
        int amount = data.yaml.getInt(path + ".amount");
        int price = data.yaml.getInt(path + ".price");
        // Only plain items, no used tools and nothing with a name
        if (player.getUniqueId().toString().equals(owner)) {
            player.sendMessage(ChatColor.RED + "This is your own order.");
            return;
        }
        if (!player.getInventory().containsAtLeast(new ItemStack(type), amount)) {
            player.sendMessage(ChatColor.RED + "You need " + amount + " " + type.getKey().getKey() + ".");
            return;
        }
        List<Object> ready = new ArrayList<>(data.yaml.getList("ready." + owner, List.of()));
        for (int left = amount; left > 0; left -= type.getMaxStackSize()) {
            ItemStack stack = new ItemStack(type, Math.min(left, type.getMaxStackSize()));
            player.getInventory().removeItem(stack.clone());
            ready.add(stack);
        }
        data.yaml.set("ready." + owner, ready);
        data.yaml.set(path, null);
        data.save();
        Diamonds.give(player, price);
        player.sendMessage(ChatColor.GREEN + "Delivered! You got " + price + " diamonds.");
        Player buyer = Bukkit.getPlayer(UUID.fromString(owner));
        if (buyer != null) {
            buyer.sendMessage(ChatColor.GREEN + player.getName() + " delivered your order: /order collect");
        }
    }

    private void collect(Player player) {
        String path = "ready." + player.getUniqueId();
        List<Object> left = new ArrayList<>();
        for (Object item : data.yaml.getList(path, List.of())) {
            left.addAll(player.getInventory().addItem(((ItemStack) item).clone()).values());
        }
        data.yaml.set(path, left.isEmpty() ? null : left);
        data.save();
        player.sendMessage(left.isEmpty() ? ChatColor.GREEN + "You have everything."
                : ChatColor.YELLOW + "Your inventory is full. The rest waits for you.");
    }
}
